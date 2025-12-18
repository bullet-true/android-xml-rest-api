package com.example.restapiapp.ui.main

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.bumptech.glide.Glide
import com.example.restapiapp.databinding.FragmentMainBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class MainFragment : Fragment() {
    private var _binding: FragmentMainBinding? = null
    private val binding get() = _binding!!

    private val viewModel by activityViewModels<RandomUserViewModel>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentMainBinding.inflate(inflater, container, false)
        val view = binding.root
        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launchUiStateFlowCollector()
                launchUserDataFlowCollector()
                launchMessageFlowCollector()
            }
        }

        binding.buttonUpdateUser.setOnClickListener {
            viewModel.getRandomUser()
        }
    }

    private fun CoroutineScope.launchUiStateFlowCollector() = launch {
        viewModel.uiStateFlow.collect { uiState ->
            binding.buttonUpdateUser.isEnabled = uiState.isButtonUpdateEnabled
            binding.progressIndicator.isVisible = uiState.isProgressIndicatorVisible
        }
    }

    private fun CoroutineScope.launchUserDataFlowCollector() = launch {
        viewModel.userDataFlow.collect { userModel ->
            val user = userModel?.results?.firstOrNull()

            user?.let {
                Glide.with(this@MainFragment)
                    .load(it.picture.large)
                    .circleCrop()
                    .into(binding.imageViewUserAvatar)

                val name = it.name
                binding.textViewUserName.text = buildString {
                    append(name.first)
                    append(" ")
                    append(name.last)
                }

                with(binding) {
                    textViewUserCountry.text = it.location.country
                    textViewUserCity.text = it.location.city
                    textViewUserEmail.text = it.email
                }
            }
            binding.textViewInfo.text = userModel?.info.toString()
        }
    }

    private fun CoroutineScope.launchMessageFlowCollector() = launch {
        viewModel.messageFlow.collect { message ->
            Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}