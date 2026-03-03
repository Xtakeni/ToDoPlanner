package com.example.myapplication.db;

import android.content.Context;
import java.util.List;

public class TaskRepository {

    private final TaskDao taskDao;

    public TaskRepository(Context context) {
        AppDatabase db = AppDatabase.getInstance(context);
        taskDao = db.taskDao();
    }

    // ── Получение ─────────────────────────────────────────────────────────────

    public List<TaskEntity> getAll() {
        return taskDao.getAll();
    }

    public List<TaskEntity> getAllSortedByName() {
        return taskDao.getAllSortedByName();
    }

    public List<TaskEntity> getAllSortedByPriority() {
        return taskDao.getAllSortedByPriority();
    }

    public List<TaskEntity> getAllSortedByStatus() {
        return taskDao.getAllSortedByStatus();
    }

    public List<TaskEntity> search(String query) {
        return taskDao.search(query);
    }

    // ── Добавление ────────────────────────────────────────────────────────────

    public long insert(String name, String description, String status, String priority, String date) {
        TaskEntity task = new TaskEntity(name, description, status, priority, date);
        return taskDao.insert(task);
    }

    // ── Обновление ────────────────────────────────────────────────────────────

    public void update(int id, String name, String description, String status, String priority, String date) {
        TaskEntity task = taskDao.getById(id);
        if (task != null) {
            task.name        = name;
            task.description = description;
            task.status      = status;
            task.priority    = priority;
            task.date        = date;
            taskDao.update(task);
        }
    }

    // ── Удаление ──────────────────────────────────────────────────────────────

    public void deleteById(int id) {
        taskDao.deleteById(id);
    }
}
