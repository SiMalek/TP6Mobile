package com.example.gestionetudiants.ui.detail

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.gestionetudiants.EtudiantApplication
import com.example.gestionetudiants.databinding.FragmentDetailEtudiantBinding
import com.example.gestionetudiants.viewmodel.EtudiantViewModel
import com.example.gestionetudiants.viewmodel.EtudiantViewModelFactory

class DetailEtudiantFragment : Fragment() {
    private var _binding: FragmentDetailEtudiantBinding? = null
    private val binding get() = _binding!!

    private val viewModel: EtudiantViewModel by activityViewModels {
        EtudiantViewModelFactory((requireActivity().application as EtudiantApplication).repository)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentDetailEtudiantBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        viewModel.selected.observe(viewLifecycleOwner) { etudiant ->
            etudiant?.let {
                binding.textMail.text = it.mail
                binding.textClasse.text = it.classe
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}