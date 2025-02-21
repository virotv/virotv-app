package com.pixentv.tv.pages;

import static com.pixentv.shared.utils.GlobalFuncs.showPageProgressLoader;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.pixentv.R;
import com.pixentv.shared.models.PageItem;
import com.pixentv.shared.models.PageModel;
import com.pixentv.shared.models.graphics.PageGraphics;
import com.pixentv.shared.utils.AppAnalytics;
import com.pixentv.shared.utils.DataOrganizer;
import com.pixentv.shared.utils.GlobalFuncs;
import com.pixentv.shared.utils.GlobalVars;
import com.pixentv.shared.utils.Graphics;
import com.pixentv.shared.utils.WrapContentGridLayoutManager;
import com.pixentv.tv.activities.TVHome;
import com.pixentv.tv.adapters.StoreListAdapter;
import com.pixentv.tv.utils.FontStyles;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

public class TVStorePage extends Fragment {

    public TextView  genDescription, pageDesc;

    ImageView qenQrImage ;

    RecyclerView storeListing;
    StoreListAdapter storeListAdapter;
    PageModel pageModel;
    PageGraphics pageGraphics ;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View searchView =  inflater.inflate(R.layout.tv_menu_store, container, false);
        try {
            storeListing = searchView.findViewById(R.id.storeListing);
            genDescription = searchView.findViewById(R.id.genDescription);
            pageDesc = searchView.findViewById(R.id.pageDesc);
            qenQrImage = searchView.findViewById(R.id.qenQrImage);
            FontStyles.setFontArimoBold(-1, requireContext(), genDescription, false);
            FontStyles.setFontArimoBold(-1, requireContext(), pageDesc, false);

            Bundle bundle = getArguments();
            if (bundle == null) {
                return searchView;
            }
            pageModel = DataOrganizer.getPage(null, null, bundle.getInt(GlobalVars.currentPageID), bundle.getInt(GlobalVars.currentPageID));
            if (pageModel == null) {
                return searchView;
            }

            pageGraphics = Graphics.getPageGraphics(pageModel);

            List<PageItem> pageItems = Arrays.asList(pageModel.getItems());
            assert pageModel != null;
            GlobalFuncs.setUpPageTitle(searchView, pageModel, requireContext(), false, pageGraphics);

            genDescription.setText(pageModel.getPage_footer_text());
            pageDesc.setText(pageModel.getPage_descrtipion());
            Glide.with(this).asBitmap().load(pageModel.getPage_footer_action_link_qr()).into(qenQrImage);

            storeListAdapter = new StoreListAdapter(pageItems, requireContext());

            GridLayoutManager linearLayoutManager = new WrapContentGridLayoutManager(requireActivity(), 4);
            linearLayoutManager.setOrientation(LinearLayoutManager.VERTICAL);
            storeListing.setLayoutManager(linearLayoutManager);
            storeListing.setAdapter(storeListAdapter);
            storeListing.requestFocus(); // Request focus to this recycler view as soon as the page is opened.
            GlobalFuncs.setPageBg(getContext(), ((TVHome)requireActivity()).homeRootLayout, pageModel);

            showPageProgressLoader(((TVHome) requireActivity()), false);
        } catch (Exception e) {
            GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
        }
        return searchView;

    }


    @Override
    public void onResume() {
        super.onResume();
        AppAnalytics.trackScreens(requireContext(), pageModel);
    }

}
