package com.example.myapplication.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.myapplication.R
import com.example.myapplication.databinding.FragmentBerandaBinding
import com.example.myapplication.ui.MainActivity
import com.example.myapplication.ui.viewmodel.DeteksiViewModel
import com.example.myapplication.util.SessionManager

class BerandaFragment : Fragment() {

    private var _binding: FragmentBerandaBinding? = null
    private val binding get() = _binding!!

    private val deteksiVm: DeteksiViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBerandaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val sessionManager = SessionManager(requireContext())
        val username = sessionManager.getUsername()
        if (username.isNotEmpty()) {
            binding.tvGreetingUser.text = getString(R.string.petugas_greeting, username)
        }

        deteksiVm.allDeteksi.observe(viewLifecycleOwner) { list ->
            binding.tvJumlahDeteksi.text = list.size.toString()
        }

        val mainActivity = activity as? MainActivity

        binding.btnMulaiDeteksi.setOnClickListener {
            mainActivity?.navigateTo(R.id.nav_deteksi)
        }
        binding.btnLihatRiwayat.setOnClickListener {
            mainActivity?.navigateTo(R.id.nav_riwayat)
        }
        binding.cardDeteksi.setOnClickListener {
            mainActivity?.navigateTo(R.id.nav_deteksi)
        }
        binding.cardRiwayat.setOnClickListener {
            mainActivity?.navigateTo(R.id.nav_riwayat)
        }
        binding.cardPanduan.setOnClickListener {
            mainActivity?.navigateTo(R.id.nav_panduan)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
