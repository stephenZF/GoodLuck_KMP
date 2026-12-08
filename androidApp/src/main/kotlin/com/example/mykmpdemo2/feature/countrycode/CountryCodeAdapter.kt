package com.example.mykmpdemo2.feature.countrycode

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.mykmpdemo2.databinding.ItemCountryCodeBinding
import com.example.mykmpdemo2.databinding.ItemLetterHeaderBinding
import com.example.mykmpdemo2.domain.model.CountryCodeBean

/** 首字母分组列表适配器。 */
class CountryCodeAdapter(
    preferEnglishName: Boolean = false,
) : ListAdapter<CountryCodeListItem, RecyclerView.ViewHolder>(DiffCallback) {

    /** 根据当前首字母类型调整优先展示的语言。 */
    var preferEnglishName: Boolean = preferEnglishName
        set(value) {
            if (field != value) {
                field = value
                if (itemCount > 0) notifyItemRangeChanged(0, itemCount)
            }
        }

    override fun getItemViewType(position: Int): Int = when (getItem(position)) {
        is CountryCodeListItem.LetterHeader -> VIEW_HEADER
        is CountryCodeListItem.Country -> VIEW_COUNTRY
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return when (viewType) {
            VIEW_HEADER -> HeaderViewHolder(
                ItemLetterHeaderBinding.inflate(inflater, parent, false),
            )
            else -> CountryViewHolder(
                ItemCountryCodeBinding.inflate(inflater, parent, false),
            )
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = getItem(position)) {
            is CountryCodeListItem.LetterHeader -> (holder as HeaderViewHolder).bind(item)
            is CountryCodeListItem.Country -> (holder as CountryViewHolder).bind(item, preferEnglishName)
        }
    }

    private class HeaderViewHolder(
        private val binding: ItemLetterHeaderBinding,
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: CountryCodeListItem.LetterHeader) {
            binding.letterText.text = item.letter
        }
    }

    private class CountryViewHolder(
        private val binding: ItemCountryCodeBinding,
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: CountryCodeListItem.Country, preferEnglishName: Boolean) {
            val bean = item.bean
            binding.countryNameText.text = preferredName(bean, preferEnglishName)
            binding.countryPhoneText.text = buildSubtitle(bean)
        }

        private fun preferredName(
            bean: CountryCodeBean,
            preferEnglishName: Boolean,
        ): String = if (preferEnglishName) {
            bean.name_en ?: bean.name_zh ?: bean.name_zh_tr ?: "—"
        } else {
            bean.name_zh ?: bean.name_en ?: bean.name_zh_tr ?: "—"
        }

        private fun buildSubtitle(
            bean: CountryCodeBean,
        ): String = buildList {
            bean.initial_zh?.takeIf { it.isNotBlank() }?.let { add(it) }
            bean.phone_code?.takeIf { it.isNotBlank() }?.let { add("+$it") }
            bean.international_code?.takeIf { it.isNotBlank() }?.let { add(it) }
        }.joinToString(" · ")
    }

    private object DiffCallback : DiffUtil.ItemCallback<CountryCodeListItem>() {
        override fun areItemsTheSame(
            oldItem: CountryCodeListItem,
            newItem: CountryCodeListItem,
        ): Boolean = when {
            oldItem is CountryCodeListItem.LetterHeader && newItem is CountryCodeListItem.LetterHeader ->
                oldItem.letter.equals(newItem.letter, ignoreCase = true)
            oldItem is CountryCodeListItem.Country && newItem is CountryCodeListItem.Country ->
                oldItem.bean.itemKey() == newItem.bean.itemKey()
            else -> false
        }

        override fun areContentsTheSame(
            oldItem: CountryCodeListItem,
            newItem: CountryCodeListItem,
        ): Boolean = oldItem == newItem
    }

    private companion object {
        const val VIEW_HEADER = 1
        const val VIEW_COUNTRY = 2
    }
}

/** 优先用服务端 id，缺失时依次用区号、国际代码、名称作为稳定标识。 */
private fun CountryCodeBean.itemKey(): String =
    id?.takeIf { it != 0 }?.toString()
        ?: phone_code?.takeIf { it.isNotBlank() }
        ?: international_code?.takeIf { it.isNotBlank() }
        ?: name_en?.takeIf { it.isNotBlank() }
        ?: name_zh?.takeIf { it.isNotBlank() }
        ?: name_zh_tr.orEmpty()
