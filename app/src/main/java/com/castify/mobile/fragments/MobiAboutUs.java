package com.castify.mobile.fragments;

import android.content.Intent;
import android.content.res.Configuration;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.castify.R;
import com.castify.mobile.adapters.ContactsAdapter;
import com.castify.mobile.utils.ApplovinSDK;
import com.castify.shared.models.PageItem;
import com.castify.shared.models.PageModel;
import com.castify.shared.utils.AppAnalytics;
import com.castify.shared.utils.DataOrganizer;
import com.castify.shared.utils.GlobalFuncs;
import com.castify.shared.utils.GlobalVars;
import com.castify.shared.utils.WrapContentGridLayoutManager;
import com.castify.tv.utils.FontStyles;

import org.jetbrains.annotations.NotNull;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link MobiAboutUs#newInstance} factory method to
 * create an instance of this fragment.
 */
public class MobiAboutUs extends Fragment implements ContactsAdapter.OnContactClickLister{

    RecyclerView contactRV;
    TextView aboutUsPageTitle, aboutUsDescription, pageFooterTxt;
    Toolbar toolbar;
    PageModel pageModel;
    ImageView aboutUsBG;
    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";


    RecyclerView videoListRecyclerView;
    public MobiAboutUs() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment InitialHome.
     */
    // TODO: Rename and change types and number of parameters
    public static MobiAboutUs newInstance(String param1, String param2) {
        MobiAboutUs fragment = new MobiAboutUs();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            // TODO: Rename and change types of parameters
            String mParam1 = getArguments().getString(ARG_PARAM1);
            String mParam2 = getArguments().getString(ARG_PARAM2);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.mobile_page_about_us, container, false);
        try {
            aboutUsPageTitle = view.findViewById(R.id.aboutUsPageTitle);
            aboutUsDescription = view.findViewById(R.id.aboutUsDescription);
            contactRV = view.findViewById(R.id.contactRV);
            toolbar = view.findViewById(R.id.toolbar_main);
            pageFooterTxt = view.findViewById(R.id.mobiPageFooterTxt);
            aboutUsBG = view.findViewById(R.id.aboutUsBG);

            Bundle bundle = getArguments();
            assert bundle != null;
            int pageID = bundle.getInt(GlobalVars.currentPageID);
            pageModel = DataOrganizer.getPage(null, null, pageID, 0);
            if (pageModel == null) {
                return view;
            }
            aboutUsDescription.setText(pageModel.getPage_descrtipion());
            pageFooterTxt.setText(GlobalFuncs.checkString(pageModel.getPage_footer_text()));
            aboutUsPageTitle.setText(GlobalFuncs.checkString(pageModel.getPage_title()));
            FontStyles.setFontArimoBold(18, requireContext(), aboutUsPageTitle, true);
            GridLayoutManager linearLayoutManager = new WrapContentGridLayoutManager(getContext(), 3);
            contactRV.setLayoutManager(linearLayoutManager);

            List<PageItem> pageItems = Arrays.asList(pageModel.getItems());
            ContactsAdapter adapter = new ContactsAdapter(getContext(), this, pageItems, pageModel);
            contactRV.setAdapter(adapter);
            if (pageItems.isEmpty()) {
                contactRV.setVisibility(View.GONE);
            }
        } catch (Exception e) {
            GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
        }
        GlobalFuncs.loadImage(GlobalFuncs.getPageBg(pageModel), getContext(), aboutUsBG);
        ApplovinSDK.applovinInterAd(getActivity(), GlobalVars.AdPoints.on_page_click, pageModel.getPage_id(), null);
        ApplovinSDK.applovinBannerAd( requireActivity(), view.findViewById(R.id.maxBannerAdHolder), GlobalVars.AdPoints.on_page_click);

        return view;

    }

    @Override
    public void onConfigurationChanged(@NonNull @NotNull Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
    }

    @Override
    public void OnClickContactListener(int position, View view, PageItem videoCard) {
        String url = videoCard.getShort_link_url();
        if (GlobalFuncs.hasValue(url)) {
            Intent i = new Intent(Intent.ACTION_VIEW);
            i.setData(Uri.parse(url));
            startActivity(i);
        }
    }


    @Override
    public void onResume() {
        super.onResume();
        AppAnalytics.trackScreens(requireContext(), pageModel);
    }
}