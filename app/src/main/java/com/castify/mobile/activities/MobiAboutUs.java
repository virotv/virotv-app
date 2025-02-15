package com.castify.mobile.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.castify.R;
import com.castify.mobile.adapters.ContactsAdapter;import com.castify.shared.models.PageItem;
import com.castify.shared.models.PageModel;
import com.castify.shared.utils.AppAnalytics;

import java.util.Objects;

/**
 * Activity to display the "About Us" page
 */
public class MobiAboutUs extends AppCompatActivity implements ContactsAdapter.OnContactClickLister {
    PageModel pageModel;

    /**
     * Called when the activity is starting.
     * @param savedInstanceState If the activity is being re-initialized after
     *     previously being shut down thenthis Bundle contains the data it most
     *     recently supplied in {@link #onSaveInstanceState}.  <b><i>Note: Otherwise it is null.</i></b>
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.mobile_page_about_us);
        setupToolbar();
    }

    /**
     * Set up the toolbar with title and navigation icon
     */
    void setupToolbar() {
        TextView toolbarTitle = findViewById(R.id.toolbarTitle);
        toolbarTitle.setText(pageModel.getMenu_title());
        Objects.requireNonNull(getSupportActionBar()).setDisplayShowTitleEnabled(false);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowHomeEnabled(true);
    }

    /**
     * Called when the activity will start interacting with the user.
     */
    @Override
    protected void onResume() {
        super.onResume();
        AppAnalytics.trackScreens(this);
    }

    /**
     * Handle click events on contact items
     * @param position The position of the clicked item
     * @param view The clicked view
     * @param videoCard The PageItem associated with the clicked contact
     */
    @Override
    public void OnClickContactListener(int position, View view, PageItem videoCard) {
        String url = videoCard.getItem_description();
        Intent i = new Intent(Intent.ACTION_VIEW);
        i.setData(Uri.parse(url));
        startActivity(i);
    }

    /**
     * This hook is called whenever an item in your options menu is selected.
     * @param item The menu item that was selected.
     * @return boolean Return false to allow normal menu processing to
     *         proceed, true to consume it here.
     */
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // handle arrow click here
        if (item.getItemId() == android.R.id.home) {
            finish(); // close this activity and return to preview activity (if there is any)
        }
        return super.onOptionsItemSelected(item);
    }

}