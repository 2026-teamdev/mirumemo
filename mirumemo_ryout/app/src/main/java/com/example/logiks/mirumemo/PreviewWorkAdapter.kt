package com.example.logiks.mirumemo

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

/**
 * デザイン確認用の仮データ。
 * DB接続時に実際の作品データへ置き換える。
 */
data class PreviewWork(
    val title: String,
    val genre: String,
    val category: String,
    val imageRes: Int
)

class PreviewWorkAdapter(
    private val works: List<PreviewWork>
) : RecyclerView.Adapter<PreviewWorkAdapter.WorkViewHolder>() {

    class WorkViewHolder(
        itemView: View
    ) : RecyclerView.ViewHolder(itemView) {

        private val image: ImageView =
            itemView.findViewById(R.id.iv_work_image)

        private val title: TextView =
            itemView.findViewById(R.id.tv_work_title)

        private val genre: TextView =
            itemView.findViewById(R.id.tv_work_genre)

        private val category: TextView =
            itemView.findViewById(R.id.tv_work_category)

        fun bind(work: PreviewWork) {
            image.setImageResource(work.imageRes)
            image.contentDescription = work.title

            title.text = work.title
            genre.text = work.genre
            category.text = work.category
        }
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): WorkViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(
            R.layout.item_work,
            parent,
            false
        )

        return WorkViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: WorkViewHolder,
        position: Int
    ) {
        holder.bind(works[position])
    }

    override fun getItemCount(): Int = works.size
}