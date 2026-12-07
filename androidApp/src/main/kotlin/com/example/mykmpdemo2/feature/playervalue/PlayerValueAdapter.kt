package com.example.mykmpdemo2.feature.playervalue

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.mykmpdemo2.databinding.ItemPlayerValueBinding
import com.example.mykmpdemo2.domain.model.transfer.TransferBean

/** 球员身价列表适配器。 */
class PlayerValueAdapter : ListAdapter<TransferBean, PlayerValueAdapter.ViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemPlayerValueBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false,
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) = holder.bind(getItem(position))

    class ViewHolder(
        private val binding: ItemPlayerValueBinding,
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: TransferBean) {
            binding.rankText.text = item.position?.toString() ?: "-"
            binding.playerNameText.text = item.playerNameDisplay
            binding.teamNameText.text = item.teamNameDisplay
            binding.valueText.text = item.transfer_fee_unit?.takeIf { it.isNotBlank() }
                ?: item.market_value?.toString().orEmpty()
        }
    }

    private object DiffCallback : DiffUtil.ItemCallback<TransferBean>() {
        override fun areItemsTheSame(oldItem: TransferBean, newItem: TransferBean): Boolean =
            oldItem.id != null && oldItem.id == newItem.id ||
                oldItem.external_id != null && oldItem.external_id == newItem.external_id

        override fun areContentsTheSame(oldItem: TransferBean, newItem: TransferBean): Boolean =
            oldItem == newItem
    }
}
