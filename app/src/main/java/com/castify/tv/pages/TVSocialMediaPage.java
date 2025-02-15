package com.castify.tv.pages;

import static com.castify.shared.utils.GlobalFuncs.showPageProgressLoader;
import static com.castify.shared.utils.GlobalVars.plugins;

import android.graphics.Color;
import android.os.Bundle;
import android.text.method.ScrollingMovementMethod;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SwitchCompat;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.Fragment;

import com.castify.R;
import com.castify.shared.models.PageItem;
import com.castify.shared.models.PageModel;
import com.castify.shared.models.graphics.PageGraphics;
import com.castify.shared.utils.AppAnalytics;
import com.castify.shared.utils.DataOrganizer;
import com.castify.shared.utils.GlobalFuncs;
import com.castify.shared.utils.GlobalVars;
import com.castify.shared.utils.Graphics;
import com.castify.tv.activities.TVHome;
import com.castify.tv.utils.FontStyles;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

public class TVSocialMediaPage extends Fragment {

    GridLayout socialMediaContacts;
    public TextView aboutDesc, pageFooterTxt;

    List<PageItem> pageItems = new ArrayList<>();
    PageGraphics pageGraphics ;
    ImageView bgShadow;
    PageModel pageModel;
    ConstraintLayout webIndexingContainer;
    public static SwitchCompat webIndexingBtn;

    public TVSocialMediaPage() {}

    public static TVSocialMediaPage newInstance() {
        return new TVSocialMediaPage();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View socialMediaPageView =  inflater.inflate(R.layout.tv_menu_social_media, container, false);
        try {

            socialMediaContacts = socialMediaPageView.findViewById(R.id.socialMediaContacts);
            aboutDesc = socialMediaPageView.findViewById(R.id.aboutDesc);
            pageFooterTxt = socialMediaPageView.findViewById(R.id.pageFooterTxt);
            bgShadow = socialMediaPageView.findViewById(R.id.bgShadow);
            webIndexingContainer = socialMediaPageView.findViewById(R.id.webIndexingContainer);
            webIndexingBtn = socialMediaPageView.findViewById(R.id.webIndexingBtn);
            aboutDesc.setMovementMethod(new ScrollingMovementMethod());

            FontStyles.setFontArimoBold(-1, requireContext(), aboutDesc, false);
            socialMediaContacts.requestFocus();

            Bundle bundle = getArguments();
            assert bundle != null;
            int pageId = bundle.getInt(GlobalVars.currentPageID);
            pageModel = DataOrganizer.getPage(null, null, pageId, pageId);

            if (pageModel != null) {

                pageFooterTxt.setText(GlobalFuncs.checkString(pageModel.getPage_footer_text()));
                pageGraphics = Graphics.getPageGraphics(pageModel);
                GlobalFuncs.setUpPageTitle(socialMediaPageView, pageModel, requireContext(), true, pageGraphics);
                aboutDesc.setText(pageModel.getPage_descrtipion());
                if (pageGraphics != null && GlobalFuncs.hasValue(pageGraphics.getText_color())) {
                    aboutDesc.setTextColor(Color.parseColor(pageGraphics.getTitle_color()));
                }

                try {
                    //Get the SocialMediaPage Media Items
                    if (pageModel.getItems() != null) {
                        pageItems = Arrays.asList(pageModel.getItems());
                        if (!pageItems.isEmpty()) {
                            for (PageItem pageItem : pageItems) {
                                try {
                                    View socialMediaItem = LayoutInflater.from(requireContext()).inflate(R.layout.tv_menu_social_media_contact, null);
                                    ImageView socialMediaLogo = socialMediaItem.findViewById(R.id.socialMediaLogo);
                                    TextView socialMediaName = socialMediaItem.findViewById(R.id.socialMediaName);
                                    socialMediaName.setText(pageItem.getItem_sub_type_id_name());
//                                    TextView socialMediaURL = socialMediaItem.findViewById(R.id.socialMediaURL);
                                    ImageView socialMedaiQR = socialMediaItem.findViewById(R.id.socialMedaiQR);
                                    FontStyles.setFontArimoBold(-1, requireContext(), socialMediaName, false);
//                                    FontStyles.setFontArimoBold(-1, requireContext(), socialMediaURL, false);

//                                    socialMediaURL.setText(pageItem.getItem_description());
                                    GlobalFuncs.loadImage(pageItem.getItem_image(), requireContext(), socialMediaLogo);
                                    GlobalFuncs.loadImage(pageItem.getQr_img(), requireContext(), socialMedaiQR);


                                    if (pageGraphics != null && GlobalFuncs.hasValue(pageGraphics.getText_color())) {
                                        socialMediaName.setTextColor(Color.parseColor(pageGraphics.getText_color()));
//                                        socialMediaURL.setTextColor(Color.parseColor(pageGraphics.getText_color()));
                                    }
                                    socialMediaContacts.addView(socialMediaItem);
                                } catch (Exception e) {
                                    GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e);
                                }
                            }
                        }
                    }
                } catch (Exception e) {
                    GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
                }
                if (Boolean.TRUE.equals(plugins.get(GlobalVars.PLUGINTEMPLATES.brighData.name())) && TVSocialMediaPage.webIndexingBtn != null) {
                    if (pageModel.getMenu_title().equalsIgnoreCase("settings")) {
                        webIndexingBtn.setChecked(GlobalVars.brightDataPref.getBoolean(GlobalVars.clientBrightDataEnabled, false));
                        webIndexingBtn.setOnClickListener(view -> {
                            webIndexingBtn.requestFocus();
                        });

                        webIndexingBtn.requestFocus();
                        webIndexingContainer.setVisibility(View.VISIBLE);
                    }
                }
                if (pageModel.getMenu_title().toLowerCase().contains("about")) {
                    socialMediaContacts.setVisibility(View.VISIBLE);
                }
            }
        } catch (Exception e) {
            GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
        }
        GlobalFuncs.setPageBg(getContext(), ((TVHome)requireActivity()).homeRootLayout, pageModel);
        showPageProgressLoader(((TVHome) requireActivity()), false);
        return socialMediaPageView;
    }

    @Override
    public void onResume() {
        super.onResume();
        AppAnalytics.trackScreens(requireContext(), pageModel);
    }
}
