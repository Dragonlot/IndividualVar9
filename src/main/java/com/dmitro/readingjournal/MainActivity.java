package com.dmitro.readingjournal;

import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

public class MainActivity extends AppCompatActivity implements AddBookFragment.OnBookSavedListener {

    private final BookListFragment listFragment = new BookListFragment();
    private final AddBookFragment addFragment = new AddBookFragment();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Button btnList = findViewById(R.id.btnTabList);
        Button btnAdd = findViewById(R.id.btnTabAdd);

        if (savedInstanceState == null) {
            openFragment(listFragment);
        }

        btnList.setOnClickListener(v -> {
            openFragment(listFragment);
            listFragment.reloadBooks();
        });

        btnAdd.setOnClickListener(v -> openFragment(addFragment));
    }

    private void openFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }

    @Override
    public void onBookSaved() {
        openFragment(listFragment);
        listFragment.reloadBooks();
    }
}