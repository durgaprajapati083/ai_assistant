package com.durgaprajapati.dkassistant.chatmodel;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.durgaprajapati.dkassistant.R;
import com.google.android.material.card.MaterialCardView;

import java.util.List;

public class MessageAdapter extends RecyclerView.Adapter<MessageAdapter.MyViewHolder> {

    private List<Message> messageList;

    public MessageAdapter(List<Message> messageList) {
        this.messageList = messageList;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflates your single RelativeLayout file that contains both left and right views
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.chat_item, parent, false);
        return new MyViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
        Message message = messageList.get(position);

        if (message.getSentBy().equals(Message.SEND_BY_ME)) {
            holder.rightChatView.setVisibility(View.VISIBLE);
            holder.leftChatView.setVisibility(View.GONE);

            // Use the formatter here for user text
            holder.rightChatTextView.setText(formatMarkdownToHtml(message.getMessage()));
        } else {
            holder.leftChatView.setVisibility(View.VISIBLE);
            holder.rightChatView.setVisibility(View.GONE);

            // Use the formatter here for AI text
            holder.leftChatTextView.setText(formatMarkdownToHtml(message.getMessage()));
        }
    }

    @Override
    public int getItemCount() {
        return messageList.size();
    }

    public static class MyViewHolder extends RecyclerView.ViewHolder {
        MaterialCardView leftChatView, rightChatView;
        TextView leftChatTextView, rightChatTextView;
        ImageView chatGPTIcon, personIcon;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);

            // Link the exact IDs defined inside your RelativeLayout XML file
            leftChatView = itemView.findViewById(R.id.left_chat_view);
            rightChatView = itemView.findViewById(R.id.right_chat_view);

            leftChatTextView = itemView.findViewById(R.id.left_chat_text_view);
            rightChatTextView = itemView.findViewById(R.id.right_chat_text_view);

            chatGPTIcon = itemView.findViewById(R.id.chatGPT_icon);
            personIcon = itemView.findViewById(R.id.person);
        }
    }

    private android.text.Spanned formatMarkdownToHtml(String text) {
        if (text == null) return new android.text.SpannableString("");

        // 1. Convert headers (### Heading) to HTML bold tags with clean spacing
        text = text.replaceAll("###\\s*(.*?)(?=\\n|$)", "<br><b>$1</b><br>");

        // 2. Convert standard bold markers (**text**) into clean HTML bold tags
        text = text.replaceAll("\\*\\*(.*?)\\*\\*", "<b>$1</b>");

        // 3. Clean up generic horizontal divider lines (---)
        text = text.replaceAll("---", "<br>");

        // 4. Convert plain newlines to HTML break tags so formatting matches perfectly
        text = text.replaceAll("\n", "<br>");

        // Render cleanly across both older and newer Android OS API builds
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.N) {
            return android.text.Html.fromHtml(text, android.text.Html.FROM_HTML_MODE_COMPACT);
        } else {
            return android.text.Html.fromHtml(text);
        }
    }


}