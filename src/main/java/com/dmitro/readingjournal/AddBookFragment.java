package com.dmitro.readingjournal;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RatingBar;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class AddBookFragment extends Fragment {

    public interface OnBookSavedListener {
        void onBookSaved();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_add_book, container, false);

        EditText etTitle = view.findViewById(R.id.etTitle);
        EditText etAuthor = view.findViewById(R.id.etAuthor);
        EditText etCurrent = view.findViewById(R.id.etCurrentPages);
        EditText etTotal = view.findViewById(R.id.etTotalPages);
        RatingBar ratingBar = view.findViewById(R.id.ratingBar);
        Button btnSave = view.findViewById(R.id.btnSaveBook);

        btnSave.setOnClickListener(v -> {
            String title = etTitle.getText().toString().trim();
            String author = etAuthor.getText().toString().trim();
            String curStr = etCurrent.getText().toString().trim();
            String totStr = etTotal.getText().toString().trim();
            float rating = ratingBar.getRating();

            if (title.isEmpty() || author.isEmpty() || curStr.isEmpty() || totStr.isEmpty()) {
                Toast.makeText(requireContext(), "Заповніть усі поля", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                int current = Integer.parseInt(curStr);
                int total = Integer.parseInt(totStr);
                if (total <= 0 || current < 0 || current > total) {
                    Toast.makeText(requireContext(), "Некоректна кількість сторінок", Toast.LENGTH_SHORT).show();
                    return;
                }

                BookDbHelper dbHelper = new BookDbHelper(requireContext());
                dbHelper.insertBook(new Book(title, author, current, total, rating));

                etTitle.setText("");
                etAuthor.setText("");
                etCurrent.setText("");
                etTotal.setText("");
                ratingBar.setRating(4.0f);

                Toast.makeText(requireContext(), "Збережено в SQLite", Toast.LENGTH_SHORT).show();
                if (getActivity() instanceof OnBookSavedListener) {
                    ((OnBookSavedListener) getActivity()).onBookSaved();
                }
            } catch (NumberFormatException e) {
                Toast.makeText(requireContext(), "Введіть коректні числа", Toast.LENGTH_SHORT).show();
            }
        });

        return view;
    }
}