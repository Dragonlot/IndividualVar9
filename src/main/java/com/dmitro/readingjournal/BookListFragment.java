package com.dmitro.readingjournal;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class BookListFragment extends Fragment {

    private BookDbHelper dbHelper;
    private ListView lvBooks;
    private TextView tvStats;
    private final List<Book> books = new ArrayList<>();
    private final List<String> rows = new ArrayList<>();
    private ArrayAdapter<String> adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_book_list, container, false);

        dbHelper = new BookDbHelper(requireContext());
        tvStats = view.findViewById(R.id.tvStats);
        lvBooks = view.findViewById(R.id.lvBooks);
        Button btnClear = view.findViewById(R.id.btnClearAll);

        adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_list_item_1, rows);
        lvBooks.setAdapter(adapter);

        btnClear.setOnClickListener(v -> {
            if (books.isEmpty()) {
                Toast.makeText(requireContext(), "Список порожній", Toast.LENGTH_SHORT).show();
                return;
            }
            new AlertDialog.Builder(requireContext())
                    .setTitle("Очищення БД")
                    .setMessage("Видалити всі записи з SQLite?")
                    .setPositiveButton("Так", (d, w) -> {
                        dbHelper.clearAllBooks();
                        reloadBooks();
                    })
                    .setNegativeButton("Ні", null)
                    .show();
        });

        lvBooks.setOnItemLongClickListener((parent, itemView, position, id) -> {
            Book book = books.get(position);
            new AlertDialog.Builder(requireContext())
                    .setTitle("Видалення книги")
                    .setMessage("Видалити «" + book.getTitle() + "»?")
                    .setPositiveButton("Так", (d, w) -> {
                        dbHelper.deleteBook(book.getId());
                        reloadBooks();
                    })
                    .setNegativeButton("Ні", null)
                    .show();
            return true;
        });

        reloadBooks();
        return view;
    }

    public void reloadBooks() {
        if (dbHelper == null || adapter == null) return;
        books.clear();
        rows.clear();
        books.addAll(dbHelper.getAllBooks());

        float sumRating = 0;
        for (Book b : books) {
            sumRating += b.getRating();
            String status = b.getProgressPercent() == 100 ? "Прочитано" : "Читаю";
            rows.add(String.format(
                    Locale.getDefault(),
                    "%s — %s\nПрогрес: %d/%d (%d%%) [%s] | Оцінка: %.1f",
                    b.getTitle(), b.getAuthor(),
                    b.getCurrentPages(), b.getTotalPages(), b.getProgressPercent(),
                    status, b.getRating()
            ));
        }

        if (books.isEmpty()) {
            tvStats.setText("Книг: 0");
        } else {
            tvStats.setText(String.format(
                    Locale.getDefault(),
                    "Книг: %d | Сер. оцінка: %.1f",
                    books.size(), sumRating / books.size()
            ));
        }
        adapter.notifyDataSetChanged();
    }
}