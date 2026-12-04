package com.betsson.interviewtest

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.betsson.interviewtest.databinding.ActivityMainBinding
import com.betsson.interviewtest.ui.MainViewModel
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: MainViewModel by viewModels { MainViewModel.Factory() }
    private val itemAdapter = ItemAdapter()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupActions()
        observeBets()
    }

    private fun setupRecyclerView() {
        binding.recyclerView.apply {
            adapter = itemAdapter
            layoutManager = LinearLayoutManager(this@MainActivity)
        }
    }

    private fun setupActions() {
        binding.updateOddsButton.setOnClickListener {
            updateOdds()
        }
    }

    private fun observeBets() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.bets.collect { sortedBets ->
                    itemAdapter.submitList(sortedBets)
                }
            }
        }
    }

    fun updateOdds() {
        viewModel.updateOdds()
    }

    fun calculateOdds() {
        updateOdds()
    }
}
