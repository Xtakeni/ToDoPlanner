package com.example.myapplication.db;

import androidx.room.*;
import java.util.List;

@Dao
public interface TaskDao {

    // Получить все задачи
    @Query("SELECT * FROM tasks ORDER BY id ASC")
    List<TaskEntity> getAll();

    // Получить задачу по id
    @Query("SELECT * FROM tasks WHERE id = :id")
    TaskEntity getById(int id);

    // Добавить задачу
    @Insert
    long insert(TaskEntity task);

    // Обновить задачу
    @Update
    void update(TaskEntity task);

    // Удалить задачу
    @Delete
    void delete(TaskEntity task);

    // Удалить по id
    @Query("DELETE FROM tasks WHERE id = :id")
    void deleteById(int id);

    // Поиск по названию
    @Query("SELECT * FROM tasks WHERE name LIKE '%' || :query || '%'")
    List<TaskEntity> search(String query);

    // Фильтр по приоритету
    @Query("SELECT * FROM tasks WHERE priority = :priority ORDER BY id ASC")
    List<TaskEntity> getByPriority(String priority);

    // Фильтр по статусу
    @Query("SELECT * FROM tasks WHERE status = :status ORDER BY id ASC")
    List<TaskEntity> getByStatus(String status);

    // Сортировка по названию
    @Query("SELECT * FROM tasks ORDER BY name ASC")
    List<TaskEntity> getAllSortedByName();

    // Сортировка по приоритету
    @Query("SELECT * FROM tasks ORDER BY CASE priority " +
           "WHEN 'Критический' THEN 1 " +
           "WHEN 'Высокий' THEN 2 " +
           "WHEN 'Средний' THEN 3 " +
           "WHEN 'Низкий' THEN 4 " +
           "ELSE 5 END ASC")
    List<TaskEntity> getAllSortedByPriority();

    // Сортировка по статусу
    @Query("SELECT * FROM tasks ORDER BY status ASC")
    List<TaskEntity> getAllSortedByStatus();
}
