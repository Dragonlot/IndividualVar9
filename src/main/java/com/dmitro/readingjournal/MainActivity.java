package com.dmitro.readingjournal;

import android.app.AlertDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private static final String FILE_NAME = "reading_journal.txt";

    private EditText etTitle, etAuthor, etCurrentPages, etTotalPages;
    private RatingBar ratingBar;
    private TextView tvStats;
    private ListView lvBooks;

    private final ArrayList<Book> bookList = new ArrayList<>();
    private final ArrayList<String> displayList = new ArrayList<>();
    private ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etTitle = findViewById(R.id.etTitle);
        etAuthor = findViewById(R.id.etAuthor);
        etCurrentPages = findViewById(R.id.etCurrentPages);
        etTotalPages = findViewById(R.id.etTotalPages);
        ratingBar = findViewById(R.id.ratingBar);
        tvStats = findViewById(R.id.tvStats);
        lvBooks = findViewById(R.id.lvBooks);

        Button btnAdd = findViewById(R.id.btnAdd);
        Button btnClear = findViewById(R.id.btnClear);

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, displayList);
        lvBooks.setAdapter(adapter);

        loadBooks();
        refreshUI();

        btnAdd.setOnClickListener(v -> addBook());
        btnClear.setOnClickListener(v -> confirmClearAll());

        lvBooks.setOnItemLongClickListener((parent, view, position, id) -> {
            confirmDeleteBook(position);
            return true;
        });
    }

    private void addBook() {
        String title = etTitle.getText().toString().trim();
        String author = etAuthor.getText().toString().trim();
        String curStr = etCurrentPages.getText().toString().trim();
        String totStr = etTotalPages.getText().toString().trim();
        float rating = ratingBar.getRating();

        if (title.isEmpty() || author.isEmpty() || curStr.isEmpty() || totStr.isEmpty()) {
            Toast.makeText(this, "Заповніть усі поля", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            int current = Integer.parseInt(curStr);
            int total = Integer.parseInt(totStr);

            if (total <= 0 || current < 0 || current > total) {
                Toast.makeText(this, "Перевірте кількість сторінок", Toast.LENGTH_SHORT).show();
                return;
            }

            bookList.add(new Book(title, author, current, total, rating));
            saveBooks();
            refreshUI();

            etTitle.setText("");
            etAuthor.setText("");
            etCurrentPages.setText("");
            etTotalPages.setText("");
            ratingBar.setRating(4.0f);

            Toast.makeText(this, "Книгу додано до журналу", Toast.LENGTH_SHORT).show();
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Введіть коректні числа для сторінок", Toast.LENGTH_SHORT).show();
        }
    }

    private void confirmDeleteBook(int position) {
        Book book = bookList.get(position);
        new AlertDialog.Builder(this)
                .setTitle("Видалення запису")
                .setMessage("Видалити книгу «" + book.getTitle() + "»?")
                .setPositiveButton("Так", (dialog, which) -> {
                    bookList.remove(position);
                    saveBooks();
                    refreshUI();
                    Toast.makeText(this, "Запис видалено", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Ні", null)
                .show();
    }

    private void confirmClearAll() {
        if (bookList.isEmpty()) {
            Toast.makeText(this, "Журнал уже порожній", Toast.LENGTH_SHORT).show();
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle("Очищення журналу")
                .setMessage("Видалити всі книги з журналу читання?")
                .setPositiveButton("Очистити", (dialog, which) -> {
                    bookList.clear();
                    saveBooks();
                    refreshUI();
                    Toast.makeText(this, "Журнал очищено", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Скасувати", null)
                .show();
    }

    private void refreshUI() {
        displayList.clear();
        float totalRating = 0;

        for (Book b : bookList) {
            totalRating += b.getRating();
            String status = b.getProgressPercent() == 100 ? "Прочитано" : "Читаю";
            String item = String.format(
                    Locale.getDefault(),
                    "%s — %s\nПрогрес: %d/%d стор. (%d%%) [%s]\nОцінка: %.1f / 5.0",
                    b.getTitle(), b.getAuthor(),
                    b.getCurrentPages(), b.getTotalPages(), b.getProgressPercent(),
                    status, b.getRating()
            );
            displayList.add(item);
        }

        if (bookList.isEmpty()) {
            tvStats.setText("Книг у журналі: 0");
        } else {
            float avgRating = totalRating / bookList.size();
            tvStats.setText(String.format(
                    Locale.getDefault(),
                    "Книг у журналі: %d | Середня оцінка: %.1f",
                    bookList.size(), avgRating
            ));
        }

        adapter.notifyDataSetChanged();
    }

    private void saveBooks() {
        try (FileOutputStream fos = openFileOutput(FILE_NAME, MODE_PRIVATE)) {
            for (Book b : bookList) {
                String line = b.toFileString() + "\n";
                fos.write(line.getBytes(StandardCharsets.UTF_8));
            }
        } catch (IOException e) {
            Toast.makeText(this, "Помилка збереження: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void loadBooks() {
        bookList.clear();
        try (FileInputStream fis = openFileInput(FILE_NAME);
             InputStreamReader isr = new InputStreamReader(fis, StandardCharsets.UTF_8);
             BufferedReader reader = new BufferedReader(isr)) {
            String line;
            while ((line = reader.readLine()) != null) {
                Book b = Book.fromFileString(line);
                if (b != null) {
                    bookList.add(b);
                }
            }
        } catch (IOException ignored) {

        }
    }
}