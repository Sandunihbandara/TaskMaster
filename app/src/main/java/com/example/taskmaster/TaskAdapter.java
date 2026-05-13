package com.example.taskmaster;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.ViewHolder> {

    private List<Task> taskList;
    private Context context;

    public interface OnTaskActionListener {
        void onTaskChecked(int position, boolean isChecked);
        void onTaskDelete(int position);
        void onTaskEdit(int position);
    }

    private OnTaskActionListener listener;

    public TaskAdapter(Context context, List<Task> taskList, OnTaskActionListener listener) {
        this.context = context;
        this.taskList = taskList;
        this.listener = listener;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        CheckBox checkboxTask;
        TextView tvTaskName;
        TextView tvTaskTag;
        TextView btnEditTask;
        TextView btnDeleteTask;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            checkboxTask = itemView.findViewById(R.id.checkboxTask);
            tvTaskName = itemView.findViewById(R.id.tvTaskName);
            tvTaskTag = itemView.findViewById(R.id.tvTaskTag);
            btnEditTask = itemView.findViewById(R.id.btnEditTask);
            btnDeleteTask = itemView.findViewById(R.id.btnDeleteTask);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_task, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Task task = taskList.get(position);

        holder.tvTaskName.setText(task.getName());
        holder.tvTaskTag.setText(task.getTag());

        holder.checkboxTask.setOnCheckedChangeListener(null);
        holder.checkboxTask.setChecked(task.isDone());

        if (task.isDone()) {
            holder.tvTaskName.setPaintFlags(
                    holder.tvTaskName.getPaintFlags() | android.graphics.Paint.STRIKE_THRU_TEXT_FLAG
            );
        } else {
            holder.tvTaskName.setPaintFlags(
                    holder.tvTaskName.getPaintFlags() & (~android.graphics.Paint.STRIKE_THRU_TEXT_FLAG)
            );
        }

        holder.checkboxTask.setOnCheckedChangeListener((buttonView, isChecked) -> {
            int pos = holder.getAdapterPosition();
            if (pos != RecyclerView.NO_ID) {
                listener.onTaskChecked(pos, isChecked);
            }
        });

        holder.btnDeleteTask.setOnClickListener(v -> {
            int pos = holder.getAdapterPosition();
            if (pos != RecyclerView.NO_ID) {
                listener.onTaskDelete(pos);
            }
        });

        holder.btnEditTask.setOnClickListener(v -> {
            int pos = holder.getAdapterPosition();
            if (pos != RecyclerView.NO_ID) {
                listener.onTaskEdit(pos);
            }
        });
    }

    @Override
    public int getItemCount() {
        return taskList.size();
    }

    public void updateList(List<Task> newList) {
        this.taskList = newList;
        notifyDataSetChanged();
    }
}