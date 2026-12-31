package com.oibsip.todo.frontend.tasks;

import android.content.Context;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.TextView;
import com.oibsip.todo.R;
import com.oibsip.todo.backend.tasks.Task;

final class TaskAdapter extends ArrayAdapter<Task> {
    interface Listener {
        void onDoneChanged(Task task, boolean done);

        void onDelete(Task task);
    }

    private final Listener listener;

    TaskAdapter(Context context, Listener listener) {
        super(context, 0);
        this.listener = listener;
    }

    @Override
    public View getView(int position, View recycled, ViewGroup parent) {
        View view = recycled != null
                ? recycled
                : LayoutInflater.from(getContext()).inflate(R.layout.item_task, parent, false);
        Task task = getItem(position);

        TextView name = view.findViewById(R.id.name);
        name.setText(task.name);
        int flags = name.getPaintFlags();
        name.setPaintFlags(task.done
                ? flags | Paint.STRIKE_THRU_TEXT_FLAG
                : flags & ~Paint.STRIKE_THRU_TEXT_FLAG);
        name.setTextColor(getContext().getColor(task.done ? R.color.muted : R.color.ink));

        TextView notes = view.findViewById(R.id.notes);
        notes.setText(task.notes);
        notes.setVisibility(task.notes.isEmpty() ? View.GONE : View.VISIBLE);

        CheckBox done = view.findViewById(R.id.done);
        // Remove the old listener first: rows are reused for other tasks.
        done.setOnCheckedChangeListener(null);
        done.setChecked(task.done);
        done.setContentDescription(task.name);
        done.setOnCheckedChangeListener((button, checked) -> listener.onDoneChanged(task, checked));

        View delete = view.findViewById(R.id.delete);
        delete.setContentDescription(getContext().getString(R.string.delete_task, task.name));
        delete.setOnClickListener(button -> listener.onDelete(task));
        return view;
    }
}
