package com.example.tp4.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tp4.R;
import com.example.tp4.database.SecureMemo;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MemoAdapter extends RecyclerView.Adapter<MemoAdapter.MemoHolder> {
    
    private final List<SecureMemo> memos;
    
    public MemoAdapter(List<SecureMemo> list) {
        this.memos = list;
    }
    
    @NonNull
    @Override
    public MemoHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_note, parent, false);
        return new MemoHolder(v);
    }
    
    @Override
    public void onBindViewHolder(@NonNull MemoHolder holder, int position) {
        SecureMemo m = memos.get(position);
        holder.fillData(m);
    }
    
    @Override
    public int getItemCount() {
        return memos.size();
    }
    
    static class MemoHolder extends RecyclerView.ViewHolder {
        private final TextView titleTxt;
        private final TextView bodyTxt;
        private final TextView dateTxt;
        
        public MemoHolder(@NonNull View itemView) {
            super(itemView);
            titleTxt = itemView.findViewById(R.id.tvNoteTitle);
            bodyTxt = itemView.findViewById(R.id.tvNoteContent);
            dateTxt = itemView.findViewById(R.id.tvNoteDate);
        }
        
        public void fillData(SecureMemo item) {
            titleTxt.setText(item.getMemoTitle());
            bodyTxt.setText(item.getMemoBody());
            
            SimpleDateFormat df = new SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault());
            dateTxt.setText(df.format(new Date(item.getTimestampCreated())));
        }
    }
}
