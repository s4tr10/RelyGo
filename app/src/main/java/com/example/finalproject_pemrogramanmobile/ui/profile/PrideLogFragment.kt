package com.example.finalproject_pemrogramanmobile.ui.profile

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.finalproject_pemrogramanmobile.MainActivity
import com.example.finalproject_pemrogramanmobile.databinding.FragmentProfilePrideBinding
import com.example.finalproject_pemrogramanmobile.databinding.ItemPrideRecordBinding
import java.text.DateFormat
import java.util.Date

class PrideLogFragment : Fragment() {

    private var _binding: FragmentProfilePrideBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfilePrideBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val act = requireActivity() as MainActivity
        val records = act.prefs.getCompletedGuides()
        binding.containerPrideLog.removeAllViews()

        if (records.isEmpty()) {
            binding.tvPrideEmpty.visibility = View.VISIBLE
            return
        }
        binding.tvPrideEmpty.visibility = View.GONE
        val df = DateFormat.getDateInstance(DateFormat.MEDIUM)
        records.forEach { rec ->
            val itemBinding = ItemPrideRecordBinding.inflate(
                layoutInflater,
                binding.containerPrideLog,
                false
            )
            itemBinding.tvPrideTitle.text = rec.titleSnapshot
            itemBinding.tvPrideDate.text = df.format(Date(rec.completedAtMillis))
            binding.containerPrideLog.addView(itemBinding.root)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
