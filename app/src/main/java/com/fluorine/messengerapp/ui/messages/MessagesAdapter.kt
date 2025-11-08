package com.fluorine.messengerapp.ui.messages

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.fluorine.messengerapp.R
import com.fluorine.messengerapp.data.model.responses.MessageResponse
import java.text.SimpleDateFormat
import java.util.*

class MessagesAdapter(
    private var messages: List<MessageResponse>,
    private val currentUserId: String
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        private const val TYPE_MY_MESSAGE = 0
        private const val TYPE_OTHER_MESSAGE = 1

        // Форматы дат для парсинга
        private val inputFormats = arrayOf(
            SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault()),
            SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.getDefault()),
            SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        )

        // Формат для вывода времени
        private val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
        private val dateTimeFormat = SimpleDateFormat("dd.MM.yy HH:mm", Locale.getDefault())

        init {
            // Устанавливаем UTC для входных форматов (если время в UTC)
            inputFormats.forEach { it.timeZone = TimeZone.getTimeZone("UTC") }
        }
    }

    inner class MyMessageViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvMessage: TextView = itemView.findViewById(R.id.tvMessage)
        private val tvTime: TextView = itemView.findViewById(R.id.tvTime)

        fun bind(message: MessageResponse) {
            tvMessage.text = message.content
            tvTime.text = formatMessageTime(message.sentAt)
        }
    }

    inner class OtherMessageViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvMessage: TextView = itemView.findViewById(R.id.tvMessage)
        private val tvSender: TextView = itemView.findViewById(R.id.tvSender)
        private val tvTime: TextView = itemView.findViewById(R.id.tvTime)

        fun bind(message: MessageResponse) {
            tvMessage.text = message.content
            tvSender.text = message.senderUsername
            tvTime.text = formatMessageTime(message.sentAt)
        }
    }

    override fun getItemViewType(position: Int): Int {
        return if (messages[position].senderId == currentUserId) {
            TYPE_MY_MESSAGE
        } else {
            TYPE_OTHER_MESSAGE
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            TYPE_MY_MESSAGE -> {
                val view = LayoutInflater.from(parent.context)
                    .inflate(R.layout.item_message_my, parent, false)
                MyMessageViewHolder(view)
            }
            else -> {
                val view = LayoutInflater.from(parent.context)
                    .inflate(R.layout.item_message_other, parent, false)
                OtherMessageViewHolder(view)
            }
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val message = messages[position]
        when (holder) {
            is MyMessageViewHolder -> holder.bind(message)
            is OtherMessageViewHolder -> holder.bind(message)
        }
    }

    override fun getItemCount(): Int = messages.size

    fun updateMessages(newMessages: List<MessageResponse>) {
        this.messages = newMessages
        notifyDataSetChanged()
    }

    /**
     * Форматирует время сообщения в читаемый вид
     */
    private fun formatMessageTime(dateString: String): String {
        return try {
            // Пробуем разные форматы даты
            var parsedDate: Date? = null
            for (format in inputFormats) {
                try {
                    parsedDate = format.parse(dateString)
                    if (parsedDate != null) break
                } catch (e: Exception) {
                    // Пробуем следующий формат
                    continue
                }
            }

            if (parsedDate == null) {
                // Если не удалось распарсить, возвращаем оригинальную строку или "??:??"
                return "??:??"
            }

            // Определяем, сегодня ли было сообщение
            val now = Calendar.getInstance()
            val messageDate = Calendar.getInstance().apply { time = parsedDate }

            val isToday = now.get(Calendar.YEAR) == messageDate.get(Calendar.YEAR) &&
                    now.get(Calendar.DAY_OF_YEAR) == messageDate.get(Calendar.DAY_OF_YEAR)

            val isThisYear = now.get(Calendar.YEAR) == messageDate.get(Calendar.YEAR)

            return when {
                isToday -> {
                    // Сегодня - показываем только время
                    timeFormat.format(parsedDate)
                }
                isThisYear -> {
                    // В этом году, но не сегодня - показываем дату и время
                    dateTimeFormat.format(parsedDate)
                }
                else -> {
                    // В прошлых годах - показываем полную дату
                    dateTimeFormat.format(parsedDate)
                }
            }
        } catch (e: Exception) {
            // В случае ошибки возвращаем исходную строку или заглушку
            "??:??"
        }
    }

    /**
     * Альтернативный упрощенный метод форматирования (только время)
     */
    private fun formatSimpleTime(dateString: String): String {
        return try {
            var parsedDate: Date? = null
            for (format in inputFormats) {
                try {
                    parsedDate = format.parse(dateString)
                    if (parsedDate != null) break
                } catch (e: Exception) {
                    continue
                }
            }
            parsedDate?.let { timeFormat.format(it) } ?: "??:??"
        } catch (e: Exception) {
            "??:??"
        }
    }
}