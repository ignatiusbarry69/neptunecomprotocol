package id.co.softorb.app.coindispenser

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.AsyncListDiffer
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import id.co.softorb.eurolocker.R
import id.co.softorb.eurolocker.databinding.ItemDeviceBinding
import java.util.Locale

class USBTypeListAdapter: RecyclerView.Adapter<USBTypeListAdapter.PaymentHistoryViewHolder>() {
    inner class PaymentHistoryViewHolder(private val binding: ItemDeviceBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(item: ListItem) {
            binding.apply {
                if (item.driver == null) text1.text = "<no driver>"
//                else if (item.driver.ports.size === 1) text1.setText(
//                    item.driver.replace("SerialDriver", "")
//                )
                else text1.setText(
                    item.driver::class.simpleName?.replace("SerialDriver", "")
                )
                text2.text = String.format(
                    Locale.US,
                    "Vendor %04X, Product %04X",
                    item.device.vendorId,
                    item.device.productId
                )
                itemBody.background=if (item.clicked) {
                    ContextCompat.getDrawable(itemView.context, R.color.grey)
                } else {
                    ContextCompat.getDrawable(itemView.context, R.color.white)
                }
                root.setOnClickListener {
                    onItemClick?.invoke(item)
                }
            }
        }
    }

    private val diffUtil = object : DiffUtil.ItemCallback<ListItem>() {
        override fun areItemsTheSame(oldItem: ListItem, newItem: ListItem): Boolean {
            return oldItem.driver == newItem.driver
        }

        override fun areContentsTheSame(oldItem: ListItem, newItem: ListItem): Boolean {
            return oldItem == newItem
        }
    }

    val differ = AsyncListDiffer(this, diffUtil)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PaymentHistoryViewHolder {
        return PaymentHistoryViewHolder(
            ItemDeviceBinding.inflate(
                LayoutInflater.from(parent.context)
            )
        )
    }

    override fun onBindViewHolder(holder: PaymentHistoryViewHolder, position: Int) {
        val info = differ.currentList[position]

        holder.bind(info)
    }

    var onItemClick: ((ListItem) -> Unit)? = null

    override fun getItemCount(): Int {
        return differ.currentList.size
    }
}