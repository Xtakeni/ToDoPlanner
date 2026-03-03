package com.example.myapplication;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;

import java.util.Calendar;

public class TaskDetailActivity extends AppCompatActivity {

    public static final String EXTRA_TASK_ID       = "task_id";
    public static final String EXTRA_TASK_NAME     = "task_name";
    public static final String EXTRA_TASK_DESC     = "task_desc";
    public static final String EXTRA_TASK_STATUS   = "task_status";
    public static final String EXTRA_TASK_PRIORITY = "task_priority";
    public static final String EXTRA_TASK_DATE     = "task_date";

    public static final int RESULT_DELETED = 101;
    public static final int RESULT_EDITED  = 102;

    private TextView       tvTaskName, tvTaskDesc, tvPriorityChip, tvDate;
    private Spinner        spinnerStatus;
    private MaterialButton btnDelete, btnEdit;

    private int    taskId;
    private String currentName, currentDesc, currentPriority, currentDate;

    private final String[] statuses   = {"Новая", "Выполняется", "Завершена"};
    private final String[] priorities = {"Критический", "Высокий", "Средний", "Низкий"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.task_detail);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        tvTaskName     = findViewById(R.id.tv_task_name);
        tvTaskDesc     = findViewById(R.id.tv_task_desc);
        tvPriorityChip = findViewById(R.id.tv_priority_chip);
        tvDate         = findViewById(R.id.tv_date);
        spinnerStatus  = findViewById(R.id.spinner_status);
        btnDelete      = findViewById(R.id.btn_delete);
        btnEdit        = findViewById(R.id.btn_edit);

        Intent intent   = getIntent();
        taskId          = intent.getIntExtra(EXTRA_TASK_ID, -1);
        currentName     = intent.getStringExtra(EXTRA_TASK_NAME);
        currentDesc     = intent.getStringExtra(EXTRA_TASK_DESC);
        currentPriority = intent.getStringExtra(EXTRA_TASK_PRIORITY);
        currentDate     = intent.getStringExtra(EXTRA_TASK_DATE);
        String currentStatus = intent.getStringExtra(EXTRA_TASK_STATUS);

        tvTaskName.setText(currentName);
        tvTaskDesc.setText(currentDesc);
        tvDate.setText(currentDate != null && !currentDate.isEmpty() ? currentDate : "Не указан");

        setupPriorityChip(currentPriority);
        setupStatusSpinner(currentStatus);

        findViewById(R.id.btn_pick_date).setOnClickListener(v -> showDatePicker());

        btnDelete.setOnClickListener(v ->
                new AlertDialog.Builder(this)
                        .setTitle("Удалить задачу?")
                        .setMessage("Вы уверены, что хотите удалить «" + currentName + "»?")
                        .setPositiveButton("Удалить", (d, w) -> {
                            Intent result = new Intent();
                            result.putExtra(EXTRA_TASK_ID, taskId);
                            setResult(RESULT_DELETED, result);
                            finish();
                        })
                        .setNegativeButton("Отмена", null)
                        .show());

        btnEdit.setOnClickListener(v -> showEditDialog());
    }

    private void setupPriorityChip(String priority) {
        if (priority == null) return;
        tvPriorityChip.setText(priority);
        int color;
        switch (priority) {
            case "Критический": color = android.graphics.Color.parseColor("#E53935"); break;
            case "Высокий":     color = android.graphics.Color.parseColor("#FB8C00"); break;
            case "Средний":     color = android.graphics.Color.parseColor("#F4A400"); break;
            default:            color = android.graphics.Color.parseColor("#43A047"); break;
        }
        tvPriorityChip.getBackground().setTint(color);
    }

    private void setupStatusSpinner(String currentStatus) {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, statuses);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerStatus.setAdapter(adapter);
        if (currentStatus != null) {
            for (int i = 0; i < statuses.length; i++) {
                if (statuses[i].equals(currentStatus)) { spinnerStatus.setSelection(i); break; }
            }
        }
    }

    private void showDatePicker() {
        Calendar today = Calendar.getInstance();
        Calendar cal   = Calendar.getInstance();

        // Парсим текущую дату если есть
        if (currentDate != null && currentDate.contains(".")) {
            try {
                String[] p = currentDate.split("\\.");
                cal.set(Integer.parseInt(p[2]), Integer.parseInt(p[1]) - 1, Integer.parseInt(p[0]));
            } catch (Exception ignored) {}
        }

        DatePickerDialog dialog = new DatePickerDialog(this,
                (view, year, month, day) -> {
                    currentDate = String.format("%02d.%02d.%d", day, month + 1, year);
                    tvDate.setText(currentDate);
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
        );
        // Запрещаем выбор прошедших дат
        dialog.getDatePicker().setMinDate(today.getTimeInMillis());
        dialog.show();
    }

    private void showEditDialog() {
        android.view.View dialogView = getLayoutInflater().inflate(R.layout.dialog_task, null);
        EditText etName   = dialogView.findViewById(R.id.et_task_name);
        EditText etDesc   = dialogView.findViewById(R.id.et_task_desc);
        Spinner  spPrio   = dialogView.findViewById(R.id.spinner_priority);
        Spinner  spStatus = dialogView.findViewById(R.id.spinner_status);

        etName.setText(currentName);
        etDesc.setText(currentDesc);

        spPrio.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, priorities));
        spStatus.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, statuses));

        for (int i = 0; i < priorities.length; i++)
            if (priorities[i].equals(currentPriority)) { spPrio.setSelection(i); break; }
        String sel = statuses[spinnerStatus.getSelectedItemPosition()];
        for (int i = 0; i < statuses.length; i++)
            if (statuses[i].equals(sel)) { spStatus.setSelection(i); break; }

        new AlertDialog.Builder(this)
                .setTitle("Редактировать задачу")
                .setView(dialogView)
                .setPositiveButton("Сохранить", (dialog, which) -> {
                    String newName   = etName.getText().toString().trim();
                    String newDesc   = etDesc.getText().toString().trim();
                    String newPrio   = spPrio.getSelectedItem().toString();
                    String newStatus = spStatus.getSelectedItem().toString();

                    if (newName.isEmpty()) {
                        Toast.makeText(this, "Введите название", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    currentName = newName; currentDesc = newDesc; currentPriority = newPrio;
                    tvTaskName.setText(currentName);
                    tvTaskDesc.setText(currentDesc);
                    setupPriorityChip(currentPriority);
                    setupStatusSpinner(newStatus);

                    Intent result = new Intent();
                    result.putExtra(EXTRA_TASK_ID,       taskId);
                    result.putExtra(EXTRA_TASK_NAME,     currentName);
                    result.putExtra(EXTRA_TASK_DESC,     currentDesc);
                    result.putExtra(EXTRA_TASK_STATUS,   newStatus);
                    result.putExtra(EXTRA_TASK_PRIORITY, currentPriority);
                    result.putExtra(EXTRA_TASK_DATE,     currentDate);
                    setResult(RESULT_EDITED, result);
                    Toast.makeText(this, "Задача обновлена", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Отмена", null)
                .show();
    }
}