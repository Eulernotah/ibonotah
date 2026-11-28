package com.notahtv.online.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.notahtv.online.data.SportEvent
import com.notahtv.online.data.SportsApi
import com.notahtv.online.databinding.ActivitySportsBinding
import com.notahtv.online.databinding.ItemSportBinding
import kotlinx.coroutines.launch

class SportsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySportsBinding
    private val adapter = SportsAdapter()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySportsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setOnClickListener { finish() }
        binding.rvSports.layoutManager = LinearLayoutManager(this)
        binding.rvSports.adapter = adapter

        loadMatches()
    }

    private fun loadMatches() {
        binding.progressBar.visibility = View.VISIBLE
        binding.tvEmpty.visibility = View.GONE

        lifecycleScope.launch {
            val matches = SportsApi.getTodayMatches()
            binding.progressBar.visibility = View.GONE
            if (matches.isEmpty()) {
                binding.tvEmpty.visibility = View.VISIBLE
            } else {
                adapter.submitList(matches)
            }
        }
    }

    private class SportsAdapter : RecyclerView.Adapter<SportsAdapter.VH>() {
        private var items: List<SportEvent> = emptyList()

        fun submitList(list: List<SportEvent>) {
            items = list
            notifyDataSetChanged()
        }

        inner class VH(val binding: ItemSportBinding) : RecyclerView.ViewHolder(binding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val b = ItemSportBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return VH(b)
        }

        override fun onBindViewHolder(holder: VH, position: Int) {
            val ev = items[position]
            holder.binding.tvMatchTitle.text = ev.eventName ?: "Partida"
            val timeStr = ev.time?.take(5).orEmpty()
            val leagueStr = ev.league.orEmpty()
            holder.binding.tvMatchLeague.text = if (timeStr.isNotBlank()) "$leagueStr  •  $timeStr" else leagueStr

            val scoreText = if (!ev.homeScore.isNullOrBlank() && !ev.awayScore.isNullOrBlank()) {
                "${ev.homeScore} x ${ev.awayScore}"
            } else {
                ev.status?.ifBlank { timeStr } ?: timeStr
            }
            holder.binding.tvMatchScore.text = scoreText
        }

        override fun getItemCount(): Int = items.size
    }
}
