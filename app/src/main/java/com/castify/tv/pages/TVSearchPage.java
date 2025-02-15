package com.castify.tv.pages;

import static com.castify.shared.utils.GlobalFuncs.showPageProgressLoader;
import static com.castify.shared.utils.GlobalVars.mySearchesPref;

import android.animation.Animator;
import android.animation.ValueAnimator;
import android.graphics.Color;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.ImageButton;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.constraintlayout.widget.Guideline;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.castify.R;
import com.castify.shared.models.Analytics;
import com.castify.shared.models.PageModel;
import com.castify.shared.utils.AppAnalytics;
import com.castify.shared.utils.GlobalFuncs;
import com.castify.shared.utils.PlayerUtils;
import com.castify.shared.utils.WrapContentLinearLayoutManager;
import com.castify.tv.activities.TVHome;
import com.castify.tv.rowvideos.SearchVideos;

import java.util.Objects;

public class TVSearchPage extends Fragment {
    public EditText searchInput;
    public GridLayout keyboardGrid;
    public FrameLayout searchArea;
    PageModel pageModel;
    public  ConstraintLayout searchTools;
    public ImageButton spaceBtn, deleteBtn;
    public RecyclerView suggestions;
    public Guideline searchAreaGl;
    public float  searchAreaGlMinimize = 0.12f;
    SearchVideos  searchVideos;
    public TVSearchPage() {}
    public static TVSearchPage newInstance() {
        return new TVSearchPage();
    }
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View searchView =  inflater.inflate(R.layout.tv_menu_search, container, false);
        try {
            Analytics.navigation(Analytics.NavEvents.PAGE_SEARCH);
            searchInput = searchView.findViewById(R.id.searchInput);
            searchArea = searchView.findViewById(R.id.searchArea);
            keyboardGrid = searchView.findViewById(R.id.keyboardGrid);
            searchTools = searchView.findViewById(R.id.search_tools);
            spaceBtn = searchView.findViewById(R.id.spaceBtn);
            deleteBtn = searchView.findViewById(R.id.deleteBtn);
            suggestions = searchView.findViewById(R.id.suggestions);
            searchAreaGl = searchView.findViewById(R.id.searchAreaGl);
            LinearLayoutManager linearLayoutManager = new WrapContentLinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false);
            suggestions.setLayoutManager(linearLayoutManager);
            searchInput.setFocusable(false);
            searchInput.setFocusableInTouchMode(false);

            arrowKeyDown(suggestions);
            arrowKeyDown(spaceBtn);
            arrowKeyDown(deleteBtn);

            // Set onClickListener for each button if needed
            spaceBtn.setOnClickListener(v -> {
                String text = searchInput.getText().toString() + " ";
                searchInput.setText(text.toLowerCase());
                searchInput.setSelection(searchInput.length());
                searchInput.setCursorVisible(true);
            });

            deleteBtn.setOnClickListener(view -> {
                int length = searchInput.getText().length();
                if (length > 0) {
                    searchInput.getText().delete(length - 1, length);
                }
            });

            deleteBtn.setOnLongClickListener(v -> {
                searchInput.setText(null);
                return true;
            });
            searchInput.setText(null);

            buildKeyBoard();
            FragmentManager fragmentManager = this.getParentFragmentManager();
            FragmentTransaction ft = fragmentManager.beginTransaction();
            searchVideos= SearchVideos.newInstance();
            searchVideos.intVars(keyboardGrid, pageModel, this);
            ft.replace(R.id.searchArea, searchVideos);
            ft.commit();
            keyboardGrid.setVisibility(View.VISIBLE);
            keyboardGrid.requestFocus();
            showPageProgressLoader(((TVHome) requireActivity()), false);
        } catch (Exception e) {
            GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
        }
        return searchView;
    }


    void arrowKeyDown(View view) {
        view.setOnKeyListener((v, keyCode, event) -> { // Set key listener
            if (event.getAction() == KeyEvent.ACTION_DOWN) { // Check for key down events
                if (keyCode == KeyEvent.KEYCODE_DPAD_DOWN) {
                    animateGuideline(0.62f, searchAreaGlMinimize, false, () -> searchArea.requestFocus());
                    return true; // Consume the event
                }
            }
            return false; // Do not consume the event
        });
    }
    void buildKeyBoard() {
        String[] characters = {
                "1", "2", "3", "4", "5", "6", "7", "8", "9", "0",
                "A", "B", "C", "D", "E", "F", "G", "H", "I", "J",
                "K", "L", "M", "N", "O", "P", "Q", "R", "S", "T",
                "U", "V", "W", "X", "Y", "Z", "@", ".", "-", "_"
        };

        // Populate the GridLayout with buttons
        for (String key : characters) {
            View view = LayoutInflater.from(getContext()).inflate(R.layout.tv_keyboard_button, null);
            Button button = view.findViewById(R.id.keyboardBtn);
            button.setText(key);
            buttonFocus(button);

            // Set onClickListener for each button if needed
            button.setOnClickListener(v -> {
                String text = searchInput.getText().toString();
                text +=  button.getText();
                searchInput.setText(text.toLowerCase());
            });

            // Add the button to the GridLayout
            keyboardGrid.addView(view);
        }
    }

    private void buttonFocus(Button button) {
        button.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View view, boolean b) {
                if (b) {
                    button.setTextColor(Color.parseColor("#000000"));
                }else {
                    button.setTextColor(Color.parseColor("#ffffff"));
                }
            }
        });
    }



    @Override
    public void onResume() {
        super.onResume();
        animateGuideline(searchAreaGlMinimize, 0.62f, true, () -> suggestions.requestFocus());
        AppAnalytics.trackScreens(requireContext(), pageModel);
    }

    public void animateGuideline(float start, float end, boolean showKeyBoard, Runnable runnable) {
        if (searchVideos.getSearchResultCount() <= 0) {
            return;
        }
        int duration = 80;
        if (showKeyBoard) {
            searchTools.animate().alpha(1f).setDuration(duration).withStartAction(() -> searchTools.setVisibility(View.VISIBLE)).start();
        } else {
            searchTools.animate().alpha(0f).setDuration(duration).withEndAction(() -> searchTools.setVisibility(View.GONE)).start();
            String keyWord = String.valueOf(searchInput.getText());
            PlayerUtils.addContentToPrefWithTimeKeys(mySearchesPref, keyWord );
            Analytics.event(Analytics.Events.CONTENT_SEARCH, null, keyWord);
        }
        ValueAnimator animator = ValueAnimator.ofFloat(start, end);
        animator.setDuration(duration); // duration in milliseconds

        animator.addUpdateListener(valueAnimator -> {
            float animatedValue = (float) valueAnimator.getAnimatedValue();
            searchAreaGl.setGuidelinePercent(animatedValue);
        });

        animator.addListener(new Animator.AnimatorListener() {
            @Override
            public void onAnimationStart(@NonNull Animator animator) {

            }

            @Override
            public void onAnimationEnd(@NonNull Animator animator) {
                runnable.run();
            }

            @Override
            public void onAnimationCancel(@NonNull Animator animator) {

            }

            @Override
            public void onAnimationRepeat(@NonNull Animator animator) {

            }
        });
        animator.start();
    }

}
