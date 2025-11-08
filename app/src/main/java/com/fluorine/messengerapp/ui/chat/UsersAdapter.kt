package com.fluorine.messengerapp.ui.chat

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.fluorine.messengerapp.R
import com.fluorine.messengerapp.data.network.UserInfoResponse

class UsersAdapter(
    private var users: List<UserInfoResponse>,
    private val onUserSelected: (String, Boolean) -> Unit
) : RecyclerView.Adapter<UsersAdapter.UserViewHolder>() {

    inner class UserViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvUserName: TextView = itemView.findViewById(R.id.tvUserName)
        private val tvUserEmail: TextView = itemView.findViewById(R.id.tvUserEmail)
        private val checkBox: CheckBox = itemView.findViewById(R.id.checkBox)

        fun bind(user: UserInfoResponse) {
            tvUserName.text = user.username
            tvUserEmail.text = user.email

            checkBox.setOnCheckedChangeListener(null) // Remove previous listener
            checkBox.isChecked = false

            checkBox.setOnCheckedChangeListener { _, isChecked ->
                onUserSelected(user.id, isChecked)
            }

            itemView.setOnClickListener {
                checkBox.isChecked = !checkBox.isChecked
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_user, parent, false)
        return UserViewHolder(view)
    }

    override fun onBindViewHolder(holder: UserViewHolder, position: Int) {
        holder.bind(users[position])
    }

    override fun getItemCount(): Int = users.size

    fun updateUsers(newUsers: List<UserInfoResponse>) {
        this.users = newUsers
        notifyDataSetChanged()
    }
}