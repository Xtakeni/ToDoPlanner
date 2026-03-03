package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.db.TaskEntity;
import com.example.myapplication.db.TaskRepository;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

public class MainActivity extends AppCompatActivity {

    private static final int REQUEST_CREATE = 1;
    private static final int REQUEST_DETAIL = 2;

    private TaskRepository repository;
    private List<TaskEntity> taskList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        repository = new TaskRepository(this);

        Button btnSort = findViewById(R.id.btnSort);
        FloatingActionButton fab = findViewById(R.id.fabAddTask);

        // Загружаем из БД, если пусто — добавляем тестовые данные
        taskList = repository.getAll();
        if (taskList.isEmpty()) {
            repository.insert("Подготовить отчёт",  "Сдать отчёт",           "Выполняется", "Критический", "");
            repository.insert("Практическая по БД", "Сдать практическую",    "Выполняется", "Критический", "");
            repository.insert("Доделать бит",        "Оранжировка и плагины", "Выполняется", "Средний",     "");
            taskList = repository.getAll();
        }

        renderTasks();

        // Сортировка
        btnSort.setOnClickListener(v -> {
            String[] options = {"По названию (А-Я)", "По приоритету", "По статусу"};
            new AlertDialog.Builder(this)
                    .setTitle("Сортировка")
                    .setItems(options, (dialog, which) -> {
                        if (which == 0)      taskList = repository.getAllSortedByName();
                        else if (which == 1) taskList = repository.getAllSortedByPriority();
                        else                 taskList = repository.getAllSortedByStatus();
                        renderTasks();
                        Toast.makeText(this, "Список отсортирован", Toast.LENGTH_SHORT).show();
                    }).show();
        });

        // FAB → CreateTaskActivity
        fab.setOnClickListener(v ->
                startActivityForResult(new Intent(this, CreateTaskActivity.class), REQUEST_CREATE));
    }

    private void renderTasks() {
        LinearLayout container = findViewById(R.id.tasksContainer);
        container.removeAllViews();

        for (TaskEntity task : taskList) {
            TableLayout row = new TableLayout(this);
            row.setStretchAllColumns(true);
            row.setShrinkAllColumns(true);
            row.setPadding(8, 8, 8, 8);

            TableRow tableRow = new TableRow(this);
            tableRow.addView(makeCell(task.name,        android.graphics.Color.parseColor("#1A1A2E"), true));
            tableRow.addView(makeCell(task.description, android.graphics.Color.parseColor("#666666"), false));
            tableRow.addView(makeCell(task.status,      android.graphics.Color.parseColor("#4A90D9"), false));
            tableRow.addView(makeCell(task.priority,    priorityColor(task.priority), true));
            row.addView(tableRow);

            androidx.cardview.widget.CardView card = new androidx.cardview.widget.CardView(this);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.setMargins(0, 0, 0, 12);
            card.setLayoutParams(lp);
            card.setRadius(16f);
            card.setCardElevation(4f);
            card.setCardBackgroundColor(task.priority.equals("Критический")
                    ? android.graphics.Color.parseColor("#FFF0F0")
                    : android.graphics.Color.parseColor("#FFF8F0"));
            card.addView(row);

            card.setOnClickListener(v -> {
                Intent intent = new Intent(this, TaskDetailActivity.class);
                intent.putExtra(TaskDetailActivity.EXTRA_TASK_ID,       task.id);
                intent.putExtra(TaskDetailActivity.EXTRA_TASK_NAME,     task.name);
                intent.putExtra(TaskDetailActivity.EXTRA_TASK_DESC,     task.description);
                intent.putExtra(TaskDetailActivity.EXTRA_TASK_STATUS,   task.status);
                intent.putExtra(TaskDetailActivity.EXTRA_TASK_PRIORITY, task.priority);
                intent.putExtra(TaskDetailActivity.EXTRA_TASK_DATE,     task.date);
                startActivityForResult(intent, REQUEST_DETAIL);
            });

            container.addView(card);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQUEST_CREATE && resultCode == RESULT_OK && data != null) {
            repository.insert(
                    data.getStringExtra("task_name"),
                    data.getStringExtra("task_desc"),
                    data.getStringExtra("task_status"),
                    data.getStringExtra("task_priority"),
                    data.getStringExtra("task_date")
            );
            taskList = repository.getAll();
            renderTasks();
            Toast.makeText(this, "Задача добавлена!", Toast.LENGTH_SHORT).show();
        }

        if (requestCode == REQUEST_DETAIL && data != null) {
            int id = data.getIntExtra(TaskDetailActivity.EXTRA_TASK_ID, -1);
            if (id == -1) return;

            if (resultCode == TaskDetailActivity.RESULT_DELETED) {
                repository.deleteById(id);
                Toast.makeText(this, "Задача удалена", Toast.LENGTH_SHORT).show();
            } else if (resultCode == TaskDetailActivity.RESULT_EDITED) {
                repository.update(id,
                        data.getStringExtra(TaskDetailActivity.EXTRA_TASK_NAME),
                        data.getStringExtra(TaskDetailActivity.EXTRA_TASK_DESC),
                        data.getStringExtra(TaskDetailActivity.EXTRA_TASK_STATUS),
                        data.getStringExtra(TaskDetailActivity.EXTRA_TASK_PRIORITY),
                        data.getStringExtra(TaskDetailActivity.EXTRA_TASK_DATE));
                Toast.makeText(this, "Задача обновлена", Toast.LENGTH_SHORT).show();
            }
            taskList = repository.getAll();
            renderTasks();
        }
    }

    private TextView makeCell(String text, int color, boolean bold) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(13f);
        tv.setTextColor(color);
        tv.setPadding(4, 4, 4, 4);
        tv.setMaxLines(2);
        tv.setEllipsize(android.text.TextUtils.TruncateAt.END);
        if (bold) tv.setTypeface(null, android.graphics.Typeface.BOLD);
        TableRow.LayoutParams lp = new TableRow.LayoutParams(0, TableRow.LayoutParams.WRAP_CONTENT, 1f);
        tv.setLayoutParams(lp);
        return tv;
    }

    private int priorityColor(String priority) {
        switch (priority) {
            case "Критический": return android.graphics.Color.parseColor("#E53935");
            case "Высокий":     return android.graphics.Color.parseColor("#FB8C00");
            case "Средний":     return android.graphics.Color.parseColor("#F4A400");
            default:            return android.graphics.Color.parseColor("#43A047");
        }
    }
}