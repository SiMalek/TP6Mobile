package com.example.gestionetudiants.ui.ajout

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.gestionetudiants.EtudiantApplication
import com.example.gestionetudiants.R
import com.example.gestionetudiants.data.Etudiant
import com.example.gestionetudiants.databinding.FragmentAjoutEtudiantBinding
import com.example.gestionetudiants.viewmodel.EtudiantViewModel
import com.example.gestionetudiants.viewmodel.EtudiantViewModelFactory
import com.google.android.material.snackbar.Snackbar

class AjoutEtudiantFragment : Fragment() {

    private var _binding: FragmentAjoutEtudiantBinding? = null
    private val binding get() = _binding!!

    private val viewModel: EtudiantViewModel by activityViewModels {
        EtudiantViewModelFactory((requireActivity().application as EtudiantApplication).repository)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAjoutEtudiantBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.buttonEnregistrer.setOnClickListener {
            val email = binding.editEmail.editText?.text.toString().trim()
            val classe = binding.editClasse.editText?.text.toString().trim()

            if (email.isEmpty()) {
                binding.editEmail.error = "Champ requis"
                return@setOnClickListener
            }
            if (classe.isEmpty()) {
                binding.editClasse.error = "Champ requis"
                return@setOnClickListener
            }

            viewModel.ajouterEtudiant(Etudiant(mail = email, classe = classe))
            Snackbar.make(view, "Étudiant ajouté !", Snackbar.LENGTH_SHORT).show()
            findNavController().navigate(R.id.action_ajout_to_liste)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}