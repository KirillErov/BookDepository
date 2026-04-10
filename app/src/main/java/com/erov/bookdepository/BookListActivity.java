package com.erov.bookdepository;
import androidx.fragment.app.Fragment;

import ru.erov.bookdepository.BookListFragment;

public class BookListActivity extends SingleFragmentActivity {
    @Override
    protected Fragment createFragment() {
        return new BookListFragment();
    }
}

