package ru.erov.bookdepository;

import android.net.Uri;
import java.util.Date;
import java.util.UUID;

public class Book {
    private UUID mId;
    private String mTitle;
    private Date mDate;
    private boolean mReaded;
    private Uri mCoverUri;

    public Book() {
        mId = UUID.randomUUID();
        mDate = new Date();
    }

    public Book(UUID id) {
        mId = id;
        mDate = new Date();
    }

    public UUID getId() {
        return mId;
    }

    public String getTitle() {
        return mTitle;
    }

    public void setTitle(String title) {
        mTitle = title;
    }

    public Date getDate() {
        return mDate;
    }

    public void setDate(Date date) {
        mDate = date;
    }

    public boolean isReaded() {
        return mReaded;
    }

    public void setReaded(boolean readed) {
        mReaded = readed;
    }

    public Uri getCoverUri() {
        return mCoverUri;
    }

    public void setCoverUri(Uri coverUri) {
        mCoverUri = coverUri;
    }

    // Метод для получения имени файла фотографии
    public String getPhotoFilename() {
        return "IMG_" + getId().toString() + ".jpg";
    }
}
