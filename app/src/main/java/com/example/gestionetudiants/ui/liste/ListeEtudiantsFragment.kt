package com.example.gestionetudiants.ui.liste

import android.os.Bundle
import android.view.*
import android.widget.EditText
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.gestionetudiants.EtudiantApplication
import com.example.gestionetudiants.R
import com.example.gestionetudiants.databinding.FragmentListeEtudiantsBinding
import com.example.gestionetudiants.data.Etudiant
import com.example.gestionetudiants.viewmodel.EtudiantViewModel
import com.example.gestionetudiants.viewmodel.EtudiantViewModelFactory

class ListeEtudiantsFragment : Fragment() {

    private var _binding: FragmentListeEtudiantsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: EtudiantViewModel by activityViewModels {
        EtudiantViewModelFactory((requireActivity().application as EtudiantApplication).repository)
    }

    private lateinit var adapter: EtudiantAdapter
    private var isSearching = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setHasOptionsMenu(true)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentListeEtudiantsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = EtudiantAdapter(
            onClick = { etudiant ->
                viewModel.select(etudiant)
                findNavController().navigate(R.id.action_liste_to_detail)
            },
            onUpdate = { etudiant ->
                showUpdateDialog(etudiant)
            },
            onDelete = { etudiant ->
                showDeleteConfirmation(etudiant)
            }
        )

        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@ListeEtudiantsFragment.adapter
        }

        viewModel.etudiants.observe(viewLifecycleOwner) { list ->
            if (!isSearching) {
                adapter.submitList(list)
            }
        }

        viewModel.searchResults.observe(viewLifecycleOwner) { list ->
            if (isSearching) {
                adapter.submitList(list)
            }
        }

        binding.fabAdd.setOnClickListener {
            findNavController().navigate(R.id.nav_ajout_etudiant)
        }
    }

    override fun onCreateOptionsMenu(menu: Menu, inflater: MenuInflater) {
        inflater.inflate(R.menu.main, menu)
        
        val searchItem = menu.findItem(R.id.action_search)
        val searchView = searchItem?.actionView as? SearchView
        
        searchView?.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                return false
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                if (newText.isNullOrEmpty()) {
                    isSearching = false
                    viewModel.etudiants.value?.let { adapter.submitList(it) }
                } else {
                    isSearching = true
                    viewModel.setSearchQuery(newText)
                }
                return true
            }
        })
        
        searchItem?.setOnActionExpandListener(object : MenuItem.OnActionExpandListener {
            override fun onMenuItemActionExpand(item: MenuItem): Boolean {
                isSearching = true
                return true
            }

            override fun onMenuItemActionCollapse(item: MenuItem): Boolean {
                isSearching = false
                viewModel.etudiants.value?.let { adapter.submitList(it) }
                return true
            }
        })
        
        super.onCreateOptionsMenu(menu, inflater)
    }

    private fun showUpdateDialog(etudiant: Etudiant) {
        val dialogView = LayoutInflater.from(requireContext())
            .inflate(R.layout.dialog_edit_details, null)
        
        val editEmail = dialogView.findViewById<EditText>(R.id.edit_email)
        val editClasse = dialogView.findViewById<EditText>(R.id.edit_classe)
        
        editEmail.setText(etudiant.mail)
        editClasse.setText(etudiant.classe)
        
        AlertDialog.Builder(requireContext())
            .setTitle("Modifier l'étudiant")
            .setView(dialogView)
            .setPositiveButton("Enregistrer") { _, _ ->
                val newEmail = editEmail.text.toString().trim()
                val newClasse = editClasse.text.toString().trim()
                
                if (newEmail.isNotEmpty() && newClasse.isNotEmpty()) {
                    val updatedEtudiant = etudiant.copy(mail = newEmail, classe = newClasse)
                    viewModel.update(updatedEtudiant)
                }
            }
            .setNegativeButton("Annuler", null)
            .show()
    }

    private fun showDeleteConfirmation(etudiant: Etudiant) {
        AlertDialog.Builder(requireContext())
            .setTitle("Confirmer la suppression")
            .setMessage("Voulez-vous vraiment supprimer ${etudiant.mail} ?")
            .setPositiveButton("Supprimer") { _, _ ->
                viewModel.delete(etudiant)
            }
            .setNegativeButton("Annuler", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

class EtudiantAdapter(
    private val onClick: (Etudiant) -> Unit,
    private val onUpdate: (Etudiant) -> Unit,
    private val onDelete: (Etudiant) -> Unit
) : androidx.recyclerview.widget.ListAdapter<Etudiant, EtudiantAdapter.VH>(DiffCallback()) {

    class VH(view: View) : androidx.recyclerview.widget.RecyclerView.ViewHolder(view) {
        val email = view.findViewById<android.widget.TextView>(R.id.text_email)
        val classe = view.findViewById<android.widget.TextView>(R.id.text_classe)
        val btnUpdate = view.findViewById<android.widget.Button>(R.id.btn_update)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_etudiant, parent, false)
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val e = getItem(position)
        holder.email.text = e.mail
        holder.classe.text = e.classe
        holder.itemView.setOnClickListener { onClick(e) }
        holder.btnUpdate.setOnClickListener { onUpdate(e) }
        holder.itemView.setOnLongClickListener {
            onDelete(e)
            true
        }
    }

    class DiffCallback : androidx.recyclerview.widget.DiffUtil.ItemCallback<Etudiant>() {
        override fun areItemsTheSame(old: Etudiant, new: Etudiant) = old.id == new.id
        override fun areContentsTheSame(old: Etudiant, new: Etudiant) = old == new
    }
}
