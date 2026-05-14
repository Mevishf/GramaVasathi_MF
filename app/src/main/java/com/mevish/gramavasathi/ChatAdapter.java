package com.mevish.gramavasathi;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

/**
 * ChatAdapter — binds ChatMessage objects to chat bubble views.
 *
 * Author: Mevish Fatima | USN: 1VE22CS085
 * Project: Grama-Vasathi (MindMatrix VTU Internship — Project 34)
 */
public class ChatAdapter extends RecyclerView.Adapter<ChatAdapter.ChatViewHolder> {

    private Context context;
    private List<ChatMessage> messages;

    public ChatAdapter(Context context, List<ChatMessage> messages) {
        this.context  = context;
        this.messages = messages;
    }

    @NonNull
    @Override
    public ChatViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_chat_message, parent, false);
        return new ChatViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ChatViewHolder holder, int position) {
        ChatMessage msg = messages.get(position);

        if (msg.getType() == ChatMessage.TYPE_USER) {
            holder.tvUser.setVisibility(View.VISIBLE);
            holder.tvAi.setVisibility(View.GONE);
            holder.tvUser.setText(msg.getText());
        } else {
            holder.tvAi.setVisibility(View.VISIBLE);
            holder.tvUser.setVisibility(View.GONE);
            holder.tvAi.setText(msg.getText());
        }
    }

    @Override
    public int getItemCount() { return messages.size(); }

    static class ChatViewHolder extends RecyclerView.ViewHolder {
        TextView tvUser, tvAi;

        ChatViewHolder(@NonNull View itemView) {
            super(itemView);
            tvUser = itemView.findViewById(R.id.tvUserMessage);
            tvAi   = itemView.findViewById(R.id.tvAiMessage);
        }
    }
}
