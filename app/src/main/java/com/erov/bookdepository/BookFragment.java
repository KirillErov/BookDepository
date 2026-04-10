package com.erov.bookdepository;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.TextWatcher;
import android.text.format.DateFormat;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.UUID;

import ru.erov.bookdepository.Book;
import ru.erov.bookdepository.BookLab;
import ru.erov.bookdepository.PictureUtils;

public class BookFragment extends Fragment {
    public static final String EXTRA_BOOK_ID = "book_id";
    private static final int REQUEST_PHOTO = 1;
    private static final int REQUEST_DATE = 0;
    private static final String DIALOG_DATE = "DialogDate";
    private static final int REQUEST_CAMERA_PERMISSION = 2;

    private Book mBook;
    private EditText mTitleField;
    private Button mDateButton;
    private CheckBox mReadedCheckBox;
    private Button mReportButton;
    private File mPhotoFile;
    private ImageButton mPhotoButton;
    private ImageView mPhotoView;

    private Intent mCaptureImageIntent;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setHasOptionsMenu(true);
        UUID bookId = (UUID) requireActivity().getIntent().getSerializableExtra(EXTRA_BOOK_ID);
        mBook = BookLab.get(requireActivity()).getBook(bookId);
        mPhotoFile = BookLab.get(requireActivity()).getPhotoFile(mBook);
    }

    @SuppressLint("WrongViewCast")
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_book, container, false);

        mTitleField = view.findViewById(R.id.book_title);
        mTitleField.setText(mBook.getTitle());
        mTitleField.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                mBook.setTitle(s.toString());
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });

        mDateButton = view.findViewById(R.id.book_date);
        updateDate();
        mDateButton.setOnClickListener(v -> showDatePicker());

        mReadedCheckBox = view.findViewById(R.id.book_readed);
        mReadedCheckBox.setChecked(mBook.isReaded());
        mReadedCheckBox.setOnCheckedChangeListener((buttonView, isChecked) -> mBook.setReaded(isChecked));

        // Настройка камеры
        mPhotoButton = view.findViewById(R.id.book_camera);
        mPhotoView = view.findViewById(R.id.book_photo);
        mCaptureImageIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        PackageManager pm = requireActivity().getPackageManager();
        boolean canTakePhoto = mPhotoFile != null && mCaptureImageIntent.resolveActivity(pm) != null;

        if (canTakePhoto) {
            Uri uri;
            if (Build.VERSION.SDK_INT < 24) {
                uri = Uri.fromFile(mPhotoFile);
            } else {
                uri = FileProvider.getUriForFile(requireActivity(),
                        com.erov.bookdepository.BuildConfig.APPLICATION_ID + ".provider",
                        mPhotoFile);
            }
            mCaptureImageIntent.putExtra(MediaStore.EXTRA_OUTPUT, uri);
            mPhotoButton.setOnClickListener(v -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M &&
                        ActivityCompat.checkSelfPermission(requireActivity(), Manifest.permission.CAMERA)
                                != PackageManager.PERMISSION_GRANTED) {
                    requestCameraPermission();
                } else {
                    startActivityForResult(mCaptureImageIntent, REQUEST_PHOTO);
                }
            });
        } else {
            mPhotoButton.setEnabled(false);
        }
        updatePhotoView();

        // Отправка отчёта
        mReportButton = view.findViewById(R.id.book_report);
        mReportButton.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("text/plain");
            intent.putExtra(Intent.EXTRA_TEXT, getBookReport());
            intent.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.book_report_subject));
            if (intent.resolveActivity(pm) != null) {
                startActivity(Intent.createChooser(intent, getString(R.string.send_report)));
            } else {
                Toast.makeText(getActivity(), R.string.no_apps_to_send, Toast.LENGTH_SHORT).show();
            }
        });

        return view;
    }

    private void showDatePicker() {
        FragmentManager manager = getParentFragmentManager();
        DatePickerFragment dialog = DatePickerFragment.newInstance(mBook.getDate());
        dialog.setTargetFragment(BookFragment.this, REQUEST_DATE);
        dialog.show(manager, DIALOG_DATE);
    }

    private void updateDate() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());
        mDateButton.setText(sdf.format(mBook.getDate()));
    }

    private String getBookReport() {
        String readedString = mBook.isReaded() ?
                getString(R.string.book_report_readed) :
                getString(R.string.book_report_unreaded);
        String dateString = DateFormat.getDateFormat(getActivity()).format(mBook.getDate());
        return getString(R.string.book_report, mBook.getTitle(), dateString, readedString);
    }

    private void updatePhotoView() {
        if (mPhotoFile == null || !mPhotoFile.exists()) {
            mPhotoView.setImageDrawable(null);
        } else {
            Bitmap bitmap = PictureUtils.getScaledBitmap(mPhotoFile.getPath(), requireActivity());
            mPhotoView.setImageBitmap(bitmap);
        }
    }

    private void requestCameraPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            requestPermissions(new String[]{Manifest.permission.CAMERA}, REQUEST_CAMERA_PERMISSION);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_CAMERA_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(getActivity(), R.string.camera_permission_granted, Toast.LENGTH_SHORT).show();
                startActivityForResult(mCaptureImageIntent, REQUEST_PHOTO);
            } else {
                Toast.makeText(getActivity(), R.string.camera_permission_denied, Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (resultCode != Activity.RESULT_OK) return;
        if (requestCode == REQUEST_DATE) {
            Date date = (Date) data.getSerializableExtra(DatePickerFragment.EXTRA_DATE);
            mBook.setDate(date);
            updateDate();
        } else if (requestCode == REQUEST_PHOTO) {
            updatePhotoView();
        }
    }

    @Override
    public void onCreateOptionsMenu(@NonNull Menu menu, @NonNull MenuInflater inflater) {
        super.onCreateOptionsMenu(menu, inflater);
        inflater.inflate(R.menu.fragment_book, menu);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.menu_item_delete_book) {
            BookLab.get(requireActivity()).deleteBook(mBook);
            requireActivity().finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onPause() {
        super.onPause();
        BookLab.get(requireActivity()).updateBook(mBook);
    }
}