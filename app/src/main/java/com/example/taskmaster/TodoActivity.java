package com.example.taskmaster;
import android.view.MotionEvent;
import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.ArrayList;
import java.util.List;

public class TodoActivity extends AppCompatActivity implements TaskAdapter.OnTaskActionListener {

    private RecyclerView recyclerViewTasks;
    private FloatingActionButton fabAddTask;
    private TextView btnUserInfo, btnDeveloperInfo;
    private TextView tvCountAll, tvCountInProgress, tvCountDone;
    private EditText etSearch, etNewTask;
    private Button btnAddTaskOk, btnAddTaskCancel;
    private View layoutAddTask;

    private List<Task> taskList;
    private List<Task> filteredList;
    private TaskAdapter adapter;
    private SharedPrefManager prefManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_todo);

        prefManager = new SharedPrefManager(this);

        recyclerViewTasks = findViewById(R.id.recyclerViewTasks);
        fabAddTask = findViewById(R.id.fabAddTask);
        btnUserInfo = findViewById(R.id.btnUserInfo);
        btnDeveloperInfo = findViewById(R.id.btnDeveloperInfo);
        tvCountAll = findViewById(R.id.tvCountAll);
        tvCountInProgress = findViewById(R.id.tvCountInProgress);
        tvCountDone = findViewById(R.id.tvCountDone);
        etSearch = findViewById(R.id.etSearch);
        etNewTask = findViewById(R.id.etNewTask);
        btnAddTaskOk = findViewById(R.id.btnAddTaskOk);
        btnAddTaskCancel = findViewById(R.id.btnAddTaskCancel);
        layoutAddTask = findViewById(R.id.layoutAddTask);

        String username = prefManager.getUsername();
        if (!username.isEmpty()) {
            btnUserInfo.setText(String.valueOf(username.charAt(0)).toUpperCase());
        }

        setupSampleTasks();
        setupRecyclerView();
        updateCounters();

        // Make FAB draggable anywhere on screen
        fabAddTask.setOnTouchListener(new View.OnTouchListener() {
            float dX, dY;
            long startTime;
            boolean hasMoved;

            @Override
            public boolean onTouch(View view, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        dX = view.getX() - event.getRawX();
                        dY = view.getY() - event.getRawY();
                        startTime = System.currentTimeMillis();
                        hasMoved = false;
                        return true;

                    case MotionEvent.ACTION_MOVE:
                        float newX = event.getRawX() + dX;
                        float newY = event.getRawY() + dY;
                        view.setX(newX);
                        view.setY(newY);
                        hasMoved = true;
                        return true;

                    case MotionEvent.ACTION_UP:
                        long clickDuration = System.currentTimeMillis() - startTime;
                        // If tap (not drag) then show/hide panel
                        if (clickDuration < 200 && !hasMoved) {
                            if (layoutAddTask.getVisibility() == View.GONE) {
                                layoutAddTask.setVisibility(View.VISIBLE);
                                layoutAddTask.setAlpha(0f);
                                layoutAddTask.animate().alpha(1f).setDuration(200).start();
                                etNewTask.requestFocus();
                            } else {
                                layoutAddTask.animate().alpha(0f).setDuration(200).withEndAction(() ->
                                        layoutAddTask.setVisibility(View.GONE)
                                ).start();
                            }
                        }
                        return true;
                }
                return false;
            }
        });

        btnAddTaskOk.setOnClickListener(v -> {
            String taskName = etNewTask.getText().toString().trim();
            if (taskName.isEmpty()) {
                Toast.makeText(this, "Please enter a task", Toast.LENGTH_SHORT).show();
                return;
            }
            Task newTask = new Task(taskName, "General", false);
            taskList.add(newTask);
            filteredList.add(newTask);
            adapter.notifyItemInserted(filteredList.size() - 1);
            etNewTask.setText("");
            layoutAddTask.setVisibility(View.GONE);
            updateCounters();
            Toast.makeText(this, "Task added!", Toast.LENGTH_SHORT).show();
        });

        btnAddTaskCancel.setOnClickListener(v -> {
            etNewTask.setText("");
            layoutAddTask.setVisibility(View.GONE);
        });

        btnDeveloperInfo.setOnClickListener(v -> {
            startActivity(new Intent(this, DeveloperInfoActivity.class));
        });

        btnUserInfo.setOnClickListener(v -> {
            startActivity(new Intent(this, UserInfoActivity.class));
        });

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterTasks(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

//LIST TASKS
    private void setupSampleTasks() {
        taskList = new ArrayList<>();
        filteredList = new ArrayList<>();
        taskList.add(new Task("Design Todo app Figma", "Design", false));
        taskList.add(new Task("Develop Flutter app", "Develop", true));
        taskList.add(new Task("Install Docker", "DevOps", false));
        filteredList.addAll(taskList);
    }

    private void setupRecyclerView() {
        recyclerViewTasks.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TaskAdapter(this, filteredList, this);
        recyclerViewTasks.setAdapter(adapter);
    }

//COUNT TASK
    private void updateCounters() {
        int total = taskList.size();
        int done = 0;
        for (Task task : taskList) {
            if (task.isDone()) done++;
        }
        int inProgress = total - done;
        tvCountAll.setText(String.valueOf(total));
        tvCountInProgress.setText(String.valueOf(inProgress));
        tvCountDone.setText(String.valueOf(done));
    }

//FILTER TASK
    private void filterTasks(String query) {
        filteredList.clear();
        if (query.isEmpty()) {
            filteredList.addAll(taskList);
        } else {
            String lowerQuery = query.toLowerCase();
            for (Task task : taskList) {
                if (task.getName().toLowerCase().contains(lowerQuery)) {
                    filteredList.add(task);
                }
            }
        }
        adapter.notifyDataSetChanged();
    }

    @Override
    public void onTaskChecked(int position, boolean isChecked) {
        Task tappedTask = filteredList.get(position);
        tappedTask.setDone(isChecked);
        adapter.notifyItemChanged(position);
        updateCounters();
    }
//DELETE TASK
    @Override
    public void onTaskDelete(int position) {
        Task taskToDelete = filteredList.get(position);
        new AlertDialog.Builder(this)
                .setTitle("Delete Task")
                .setMessage("Delete \"" + taskToDelete.getName() + "\"?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    taskList.remove(taskToDelete);
                    filteredList.remove(position);
                    adapter.notifyItemRemoved(position);
                    updateCounters();
                    Toast.makeText(this, "Task deleted", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
//EDIT TASKS
    @Override
    public void onTaskEdit(int position) {
        Task taskToEdit = filteredList.get(position);
        EditText editText = new EditText(this);
        editText.setText(taskToEdit.getName());
        editText.setTextColor(getResources().getColor(R.color.text_white, null));
        editText.setBackgroundColor(getResources().getColor(R.color.bg_input, null));
        editText.setPadding(32, 16, 32, 16);

        new AlertDialog.Builder(this)
                .setTitle("Edit Task")
                .setView(editText)
                .setPositiveButton("Save", (dialog, which) -> {
                    String newName = editText.getText().toString().trim();
                    if (!newName.isEmpty()) {
                        taskToEdit.setName(newName);
                        adapter.notifyItemChanged(position);
                        Toast.makeText(this, "Task updated", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}