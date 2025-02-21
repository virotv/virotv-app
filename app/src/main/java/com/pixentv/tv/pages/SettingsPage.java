package com.pixentv.tv.pages;

import static com.pixentv.shared.utils.GlobalFuncs.logError;

import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.os.Bundle;

import androidx.appcompat.widget.SwitchCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.LinearLayoutManager;

import android.os.Handler;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.pixentv.R;
import com.pixentv.shared.models.Analytics;
import com.pixentv.shared.models.PageItem;
import com.pixentv.shared.models.PageModel;
import com.pixentv.shared.models.VideoCard;
import com.pixentv.shared.utils.DataOrganizer;
import com.pixentv.shared.utils.GlobalFuncs;
import com.pixentv.shared.utils.GlobalVars;
import com.pixentv.shared.utils.PageType;
import com.pixentv.tv.activities.TVHome;
import com.pixentv.tv.adapters.SettingsPageAdapter;
import com.pixentv.tv.rowvideos.WatchHistory;
import com.pixentv.tv.utils.FocusAwareRecyclerView;
import com.pixentv.tv.utils.FontStyles;
import com.pixentv.tv.utils.TVUtils;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class SettingsPage extends Fragment implements SettingsPageAdapter.OnPageFocusListener, SettingsPageAdapter.onKeyDownListener, WatchHistory.OnKeyDownListener, WatchHistory.OnClickListener, WatchHistory.OnLoadListener {
    private static final String ARG_COLUMN_COUNT = "column-count";
    private FocusAwareRecyclerView settingPagesRV;
    private SettingsPageAdapter settingsPageAdapter;
    private TextView selectedTitleSetting, message;
    private View onOpenPageFocusView;
    private PageType activePageType;
    private Button activeBtn;
    private boolean isRecyclerViewFocused = false;
    private RelativeLayout settingsContentHolder;
    int selectedWatchHistoryPosition = -1;
    List<PageItem> pageItems;
    PageModel aboutPageModel = null;
    Map<PageType, Drawable> settingsPages = new LinkedHashMap<>();
    static Handler handler;
    public SettingsPage() {
    }

    @SuppressWarnings("unused")
    public static SettingsPage newInstance(int columnCount) {
        SettingsPage fragment = new SettingsPage();
        Bundle args = new Bundle();
        args.putInt(ARG_COLUMN_COUNT, columnCount);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.tv_settings_page, container, false);
        try {
            Analytics.navigation(Analytics.NavEvents.PAGE_SETTINGS);
            settingPagesRV = view.findViewById(R.id.settingPagesRV);
            selectedTitleSetting = view.findViewById(R.id.selectedTitleSetting);
            message = view.findViewById(R.id.message);
            settingsContentHolder = view.findViewById(R.id.settingsContentHolder);
            handler = new Handler();
            settingsPages.put(PageType.WATCH_HISTORY, ContextCompat.getDrawable(requireContext(), R.drawable.icon_watch_history));
            setContactUs();
            setupAbout();
            setupPolicies(PageType.TERMS_OF_SERVICE);
            setupPolicies(PageType.PRIVACY_POLICY);
//            settingsPages.put(PageType.CONSENTS, ContextCompat.getDrawable(requireContext(), R.drawable.icon_consent));
            // Set up the RecyclerView
            settingPagesRV.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));
            settingsPageAdapter = new SettingsPageAdapter(getContext(),this,this, settingsPages);
            settingPagesRV.setAdapter(settingsPageAdapter);
            new Handler().postDelayed(()->settingPagesRV.getChildAt(0).requestFocus(), 100);
        } catch (Exception e) {
            logError(true, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e);
        }
        GlobalFuncs.showPageProgressLoader((TVHome) requireActivity(), false);
        return view;
    }

    @Override
    public void onPageFocus(boolean hasFocus, PageType pageType, int pos, Button button) {
        settingsMenuFocus(hasFocus, pos);
        if (hasFocus) {
            if (pageType == activePageType) {
                return;
            }
            activeBtn = button;
            onOpenPageFocusView = null;
            onSettingItemFocused(pageType);
            activePageType = pageType;
        }
    }


    void  settingsMenuFocus(boolean hasFocus, int pos) {
        if (hasFocus) {
            for (int i = 0; i < settingPagesRV.getChildCount(); i++) {
                try {
                    if (pos != selectedWatchHistoryPosition) {
                        LinearLayout view = (LinearLayout)  settingPagesRV.getChildAt(i);
                        Button button = (Button)view.getChildAt(0);
                        button.setSelected(false);
                        button.setTextColor(Color.WHITE);
                        Drawable d = button.getCompoundDrawables()[0];
                        d.setTint( Color.WHITE);
                    }
                } catch (Exception e) {
                    GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e);
                }
//                if (selectedWatchHistoryPosition > -1 &&  selectedWatchHistoryPosition < settingPagesRV.getChildCount()) {
//                    settingPagesRV.getChildAt(selectedWatchHistoryPosition).requestFocus();
//                    selectedWatchHistoryPosition = -1;
//                }
            }

        }
    }

    void onKeyLeftListener(View onOpenPageFocusView) {
        if (onOpenPageFocusView == null) return;
        onOpenPageFocusView.setOnKeyListener((view, keyCode, keyEvent) -> {

            if (keyEvent.getAction() == KeyEvent.ACTION_DOWN) {
                if (keyCode == KeyEvent.KEYCODE_DPAD_LEFT) {
                    if (activeBtn != null) {
                        activeBtn.requestFocus();
                    } else {
                        settingPagesRV.requestFocus();
                    }
                    return true;
                }
            }
            return false;
        });
    }
    void onSettingItemFocused(PageType pageType) {
        message.setVisibility(View.GONE);
        settingsContentHolder.setVisibility(View.VISIBLE);
        settingsContentHolder.removeAllViews();
        switch (pageType) {
            case WATCH_HISTORY:
                Analytics.click(Analytics.ClickEvents.CLICK_WATCH_HISTORY, Analytics.NavEvents.PAGE_SETTINGS);
                loadWatchHistory();
                break;
            case ABOUT:
                Analytics.click(Analytics.ClickEvents.CLICK_ABOUT, Analytics.NavEvents.PAGE_SETTINGS);
                loadAbout();
                break;
            case CONTACT_US:
                Analytics.click(Analytics.ClickEvents.CLICK_CONTACT_US, Analytics.NavEvents.PAGE_SETTINGS);
//                loadContactUs(pageType);
                break;
            case TERMS_OF_SERVICE:
                Analytics.click(Analytics.ClickEvents.CLICK_TOS, Analytics.NavEvents.PAGE_SETTINGS);
                loadPolicies(pageType);
                break;
            case PRIVACY_POLICY:
                Analytics.click(Analytics.ClickEvents.CLICK_PRIVACY, Analytics.NavEvents.PAGE_SETTINGS);
                loadPolicies(pageType);
                break;
            case CONSENTS:
                Analytics.click(Analytics.ClickEvents.CLICK_CONSENTS, Analytics.NavEvents.PAGE_SETTINGS);
                loadConsents();
                break;
        }
        settingPagesRV.setTargetFocusView(onOpenPageFocusView);
    }


    void loadContactUs(PageType pageType) {
        try {
            selectedTitleSetting.setVisibility(View.VISIBLE);
            selectedTitleSetting.setText(R.string.contact_us);

            LayoutInflater inflater = LayoutInflater.from(getContext());
            View view = inflater.inflate(R.layout.tv_settings_contact_us, null);
            ViewGroup.LayoutParams layoutParams = new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,  // Width
                    ViewGroup.LayoutParams.MATCH_PARENT   // Height
            );
            view.setLayoutParams(layoutParams);

            GridLayout socials = view.findViewById(R.id.socials);
            TextView contactEmail = view.findViewById(R.id.contactEmail);

            //Get the SocialMediaPage Media Items
            if (aboutPageModel != null && aboutPageModel.getItems() != null) {
                pageItems = Arrays.asList(aboutPageModel.getItems());
                if (!pageItems.isEmpty()) {
                    for (PageItem pageItem : pageItems) {
                        try {
                            View socialMediaItem = LayoutInflater.from(requireContext()).inflate(R.layout.tv_menu_social_media_contact, null);
                            ImageView socialMediaLogo = socialMediaItem.findViewById(R.id.socialMediaLogo);
                            TextView socialMediaName = socialMediaItem.findViewById(R.id.socialMediaName);
                            socialMediaName.setText(pageItem.getItem_sub_type_id_name());
                            ImageView socialMedaiQR = socialMediaItem.findViewById(R.id.socialMedaiQR);
                            FontStyles.setFontArimoBold(-1, requireContext(), socialMediaName, false);
                            GlobalFuncs.loadImage(pageItem.getItem_image(), requireContext(), socialMediaLogo);
                            socialMedaiQR.setImageDrawable(ContextCompat.getDrawable(requireContext(), R.drawable.bright_data));
                            socials.addView(socialMediaItem);
                        } catch (Exception e) {
                            GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e);
                        }
                    }
                }

                if (aboutPageModel.getPage_footer_text() != null) {
                    String email = aboutPageModel.getPage_footer_text().toLowerCase().replace("contact: ", "");
                    contactEmail.setText(email);
                }
            }
            settingsContentHolder.addView(view);
            Analytics.navigation(Analytics.NavEvents.PAGE_CONTACT_US);
        } catch (Exception e) {
            GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
        }
    }


    void loadWatchHistory() {
        onOpenPageFocusView = null;
        LayoutInflater inflater = LayoutInflater.from(getContext());
        View view = inflater.inflate(R.layout.tv_settings_watch_history, null);
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,  // Width
                ViewGroup.LayoutParams.WRAP_CONTENT   // Height
        );
        settingsContentHolder.setLayoutParams(layoutParams);

        selectedTitleSetting.setVisibility(View.VISIBLE);
        selectedTitleSetting.setText(R.string.watch_history_title);
        List<VideoCard> watchHistoryVideos = DataOrganizer.getVideosByPrefIds(GlobalVars.watchHistoryPref);
        Analytics.navigation(Analytics.NavEvents.PAGE_WATCH_HISTORY);
        if (watchHistoryVideos.isEmpty()) {
            showEmptyMsg("Videos you've watched will appear here");
            return;
        }
        FragmentManager fragmentManager = this.getParentFragmentManager();
        FragmentTransaction ft = fragmentManager.beginTransaction();
        WatchHistory watchHistory = new WatchHistory(this, this, this, selectedWatchHistoryPosition);
        ft.add(R.id.watchHistoryContainer, watchHistory, PageType.WATCH_HISTORY.name());
        ft.commit();
        settingsContentHolder.addView(view);
        onOpenPageFocusView = settingsContentHolder;
        if (activePageType == null) {
            activePageType = PageType.WATCH_HISTORY;
        }
    }

    void loadAbout() {
        selectedTitleSetting.setVisibility(View.VISIBLE);
        selectedTitleSetting.setText(R.string.about);
        LayoutInflater inflater = LayoutInflater.from(getContext());
        View view = inflater.inflate(R.layout.tv_settings_about, null);
        ViewGroup.LayoutParams layoutParams = new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,  // Width
                ViewGroup.LayoutParams.MATCH_PARENT   // Height
        );
        view.setLayoutParams(layoutParams);

        TextView aboutDescription = view.findViewById(R.id.aboutDescription);
        TextView appVersion = view.findViewById(R.id.appVersion);
        aboutDescription.setPadding(0, 16,16,16);
        aboutDescription.setOnFocusChangeListener((view1, hasFocus) -> {
            if (hasFocus) {
                aboutDescription.setPadding(16, 16,16,16);
                aboutDescription.setBackground(ContextCompat.getDrawable(requireContext(), R.drawable.textview_border_focused));
            } else {
                aboutDescription.setPadding(0, 16,16,16);
                aboutDescription.setBackground(null);
            }
        });


        if (GlobalVars.graphics != null && GlobalVars.graphics.getAppName() != null) {
            String appName = "About " + GlobalVars.graphics.getAppName();
            selectedTitleSetting.setText(appName);
        }


        for (PageModel pageModel : GlobalVars.allPages) {
            try {
                if (pageModel.getMenu_title() == null || pageModel.getPage_title() == null) {
                    continue;
                }
                if ( pageModel.getMenu_title().toLowerCase().contains("about") || pageModel.getPage_title().toLowerCase().contains("about") || pageModel.getMenu_title().equals("about") || pageModel.getPage_title().equals("about")) {
                    aboutDescription.setText(pageModel.getPage_descrtipion());
                    onOpenPageFocusView = aboutDescription;
                    break;
                }
            } catch (Exception e) {
                logError(true, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e);
            }
        }

        String appVersionText = "Castify " + GlobalVars.APP_VERSION;
        appVersion.setText(appVersionText);
        settingsContentHolder.addView(view);
        Analytics.navigation(Analytics.NavEvents.PAGE_ABOUT);
    }

    void loadPolicies(PageType pageType) {
        selectedTitleSetting.setVisibility(View.VISIBLE);
        if (pageType.equals(PageType.TERMS_OF_SERVICE)) {
            selectedTitleSetting.setText(R.string.tos);
        } else if(pageType.equals(PageType.PRIVACY_POLICY)) {
            selectedTitleSetting.setText(R.string.pp);
        } else if(pageType.equals(PageType.ABOUT)) {
            selectedTitleSetting.setText(R.string.about);
        }

        LayoutInflater inflater = LayoutInflater.from(getContext());
        View view = inflater.inflate(R.layout.tv_settings_help, null);
        ViewGroup.LayoutParams layoutParams = new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,  // Width
                ViewGroup.LayoutParams.MATCH_PARENT   // Height
        );

        view.setLayoutParams(layoutParams);

        TextView policyDescription = view.findViewById(R.id.policyDescription);
        policyDescription.setPadding(0, 16,16,16);
        policyDescription.setOnFocusChangeListener((view1, hasFocus) -> {
            if (hasFocus) {
                policyDescription.setPadding(16, 16,16,16);
                policyDescription.setBackground(ContextCompat.getDrawable(requireContext(), R.drawable.textview_border_focused));
            } else {
                policyDescription.setPadding(0, 16,16,16);
                policyDescription.setBackground(null);
            }
        });

        String compareString = "policy";
        if (pageType == PageType.TERMS_OF_SERVICE) {
            compareString = "terms";
        }

        if (pageType == PageType.ABOUT) {
            compareString = "about";
        }

        for (PageModel pageModel : GlobalVars.allPages) {
            try {
                if (pageModel.getMenu_title() == null || pageModel.getPage_title() == null) {
                    continue;
                }
                if ( pageModel.getMenu_title().toLowerCase().contains(compareString) || pageModel.getPage_title().toLowerCase().contains(compareString) || pageModel.getMenu_title().equals(compareString) || pageModel.getPage_title().equals(compareString)) {
                    policyDescription.setText(pageModel.getPage_descrtipion());
                    onOpenPageFocusView = policyDescription;
                    break;
                }
            } catch (Exception e) {
                logError(true, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e);
            }
        }
        settingsContentHolder.addView(view);
        Analytics.navigation(pageType.equals(PageType.PRIVACY_POLICY) ? Analytics.NavEvents.PAGE_PRIVACY :  Analytics.NavEvents.PAGE_TOS);

    }

    void loadConsents() {
        selectedTitleSetting.setVisibility(View.GONE);
        LayoutInflater inflater = LayoutInflater.from(getContext());
        View view = inflater.inflate(R.layout.tv_settings_consents, null);
        LinearLayout brightDataHolder = view.findViewById(R.id.brightDataHolder);
        brightDataHolder.setVisibility(View.GONE);
        ViewGroup.LayoutParams layoutParams = new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,  // Width
                ViewGroup.LayoutParams.MATCH_PARENT   // Height
        );
        Button showUserCentricConsent = view.findViewById(R.id.showUserCentricConsent);
        SwitchCompat webIndexingSwitch = view.findViewById(R.id.webIndexingSwitch);

        view.setLayoutParams(layoutParams);
        if (GlobalFuncs.isAmazonTV(requireContext()) || GlobalFuncs.isKindle()) {
            brightDataHolder.setVisibility(View.VISIBLE);
            showUserCentricConsent.setNextFocusDownId(webIndexingSwitch.getId());
        }
        onOpenPageFocusView = showUserCentricConsent;
        showUserCentricConsent.setOnFocusChangeListener((view12, hasFocus) -> {
            if (hasFocus) {
                showUserCentricConsent.setTextColor(Color.BLACK);
            } else {
                showUserCentricConsent.setTextColor(Color.WHITE);
            }
        });

//        showUserCentricConsent.setOnClickListener(view1 -> {
//            Analytics.click(Analytics.ClickEvents.CLICK_MANAGE_CONSENTS, Analytics.NavEvents.PAGE_SETTINGS);
//            TVUtils.showTVUserCentric(requireContext());
//        });

        webIndexingSwitch.setOnClickListener(view13 -> {
            if (webIndexingSwitch.isChecked()) {
                Analytics.click(Analytics.ClickEvents.CLICK_DISABLE_BRIGHTDATA, Analytics.NavEvents.PAGE_SETTINGS);
            } else {
                Analytics.click(Analytics.ClickEvents.CLICK_ENABLE_BRIGHTDATA, Analytics.NavEvents.PAGE_SETTINGS);
            }
        });

        settingsContentHolder.addView(view);
        Analytics.navigation(Analytics.NavEvents.PAGE_CONSENTS);
    }

    void setContactUs() {
        try {
            PageModel aboutPageModel = null;
            for (PageModel pageModel : GlobalVars.allPages) {
                try {
                    if (pageModel.getMenu_title() != null && pageModel.getMenu_title().toLowerCase().contains("about")) {
                        aboutPageModel = pageModel;
                        break;
                    }
                    if (pageModel.getPage_title() != null && pageModel.getPage_title().toLowerCase().contains("about")) {
                        aboutPageModel = pageModel;
                        break;
                    }
                } catch (Exception e) {
                    logError(true, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e);
                }
            }

            //Get the SocialMediaPage Media Items
            if (aboutPageModel != null && aboutPageModel.getItems() != null) {
                pageItems = Arrays.asList(aboutPageModel.getItems());
               if (!pageItems.isEmpty()) {
                   settingsPages.put(PageType.CONTACT_US, ContextCompat.getDrawable(requireContext(), R.drawable.icon_contact_us));
               }
            }
        } catch (Exception e) {
            GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
        }
    }

    void setupAbout() {
        for (PageModel pageModel : GlobalVars.allPages) {
            try {
                if (pageModel.getMenu_title() != null && pageModel.getMenu_title().toLowerCase().contains("about")) {
                    aboutPageModel = pageModel;
                    break;
                }
                if (pageModel.getPage_title() != null && pageModel.getPage_title().toLowerCase().contains("about")) {
                    aboutPageModel = pageModel;
                    break;
                }
            } catch (Exception e) {
                logError(true, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e);
            }
        }

        if (aboutPageModel != null) {
        settingsPages.put(PageType.ABOUT, ContextCompat.getDrawable(requireContext(), R.drawable.icon_about_focused));
//            about.setVisibility(View.GONE);
        }
    }

    void setupPolicies(PageType pageType) {
        String compareString = "policy";
        if (pageType == PageType.TERMS_OF_SERVICE) {
            compareString = "terms";
        }
        for (PageModel pageModel : GlobalVars.allPages) {
            try {
                if (pageModel.getMenu_title() == null || pageModel.getPage_title() == null) {
                    continue;
                }
                if ( pageModel.getMenu_title().toLowerCase().contains(compareString) || pageModel.getPage_title().toLowerCase().contains(compareString) || pageModel.getMenu_title().equals(compareString) || pageModel.getPage_title().equals(compareString)) {
                    if (pageType.equals(PageType.PRIVACY_POLICY)) {
//                        pp.setVisibility(View.VISIBLE);
                        settingsPages.put(PageType.PRIVACY_POLICY, ContextCompat.getDrawable(requireContext(), R.drawable.icon_privacy));
                    }

                    if (pageType.equals(PageType.TERMS_OF_SERVICE)) {
//                        tos.setVisibility(View.VISIBLE);
                        settingsPages.put(PageType.TERMS_OF_SERVICE, ContextCompat.getDrawable(requireContext(), R.drawable.icon_tos));
                    }
                    break;
                }
            } catch (Exception e) {
                logError(true, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e);
            }
        }
    }

    void showEmptyMsg(String...msg) {
        if (msg.length > 0) {
            message.setText(msg[0]);
        } else {
            message.setText(requireContext().getString(R.string.empty_settings_msg)); // Assuming you have this string
        }
        message.setVisibility(View.VISIBLE);
        settingsContentHolder.setVisibility(View.GONE);
    }

   @Override
    public void onKeyRight(Button button, int pos) {
       selectedWatchHistoryPosition = pos;
       if (onOpenPageFocusView != null) {
           button.setSelected(true);
           onOpenPageFocusView.requestFocus();
           onKeyLeftListener(onOpenPageFocusView);
       }
   }

    @Override
    public void onKeyUp(Button button) {
        button.setSelected(true);
    }

    @Override
    public void onKeyLeft(int pos) {
        Log.e("TAG", "onItemSelected");
            if (activeBtn != null ) {
                Log.e("TAG", "onItemSelected---");
                activeBtn.requestFocus();
        }
    }

    @Override
    public void onWatchHistoryItemClicked(int pos) {
//        selectedWatchHistoryPosition = pos;
        if (activePageType == PageType.WATCH_HISTORY) {
            activePageType = null;
        }
    }

    @Override
    public void onLoadWatchHistory(int pos) {
//        if (onOpenPageFocusView != null) {
//            if (activeBtn != null) {
//                activeBtn.setSelected(true);
//            }
//            new Handler().postDelayed(() -> onOpenPageFocusView.requestFocus(), 100);
//        }
    }
}
