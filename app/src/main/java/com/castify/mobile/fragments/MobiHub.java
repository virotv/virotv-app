package com.castify.mobile.fragments;

import android.content.res.Configuration;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.castify.R;
import com.castify.mobile.activities.MobiHome;
import com.castify.mobile.adapters.HubVideoAdapter;
import com.castify.shared.models.PageModel;
import com.castify.shared.models.PlayList;
import com.castify.shared.utils.DataOrganizer;
import com.castify.shared.utils.GlobalFuncs;
import com.castify.shared.utils.GlobalVars;
import com.castify.shared.utils.WrapContentGridLayoutManager;
import com.castify.tv.rowvideos.SearchVideos;

import java.util.List;
import java.util.Objects;

/**
 * A simple {@link Fragment} subclass.
 * create an instance of this fragment.
 */
public class MobiHub extends Fragment implements  HubVideoAdapter.OnVideoClickLister {
    RecyclerView hubRV;
    PageModel pageModel;


    public MobiHub() {}

    public static MobiHub newInstance() {
        return new MobiHub();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.mobi_hub, container, false);
        hubRV = view.findViewById(R.id.hubRV);
        Bundle bundle = getArguments();
        if (bundle != null) {
            int pageId = bundle.getInt(GlobalVars.currentPageID);
            //Check if page has categories
            PageModel pageModel = DataOrganizer.getPage(null, null, pageId, pageId);
            if (pageModel != null) {
                List<PlayList> playLists = DataOrganizer.getPageCategories(pageModel);
                GridLayoutManager layoutManager = new WrapContentGridLayoutManager(getContext(),1);
                hubRV.setLayoutManager(layoutManager);
                HubVideoAdapter hubVideoAdapter = new HubVideoAdapter(getContext(), this, pageModel, playLists);
                hubRV.setAdapter(hubVideoAdapter);

            }
        }

        return view;
    }

    @Override
    public void onConfigurationChanged(@NonNull Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        configuration(newConfig.orientation);
    }

    void configuration(int orientation) {

    }


    @Override
    public void onResume() {
        super.onResume();
//        AppAnalytics.trackScreens(requireContext(), pageModel);
    }


    /**
     * Handles the click event on a video item in the list.
     *
     * @param position The position of the clicked video item.
     * @param view     The view that was clicked.
     * @param playList The playlist associated with the clicked video item.
     */
    public void OnClickVideoLister(int position, View view, PlayList playList) {
        // Create a new instance of the MobiInitialHome fragment.
        MobiInitialHome initialHomeFrag = new MobiInitialHome();
        // Get the FragmentManager and begin a transaction.
        FragmentManager fm = requireActivity().getSupportFragmentManager();
        FragmentTransaction ft = fm.beginTransaction();
        // Create a bundle to pass data to the fragment.
        Bundle bundle = new Bundle();
        // Add the playlist ID to the bundle.
        bundle.putString(GlobalVars.currentPlayListTag, playList.getEntity_id());
        // Indicate that this is a category click.
        bundle.putBoolean("is_a_cat", true);// Set the bundle as arguments for the fragment.
        initialHomeFrag.setArguments(bundle);
        // Add the transaction to the back stack.
        ft.addToBackStack(null);
        // Replace the current fragment with the MobiInitialHome fragment.
        ft.replace(R.id.mobile_content_frame, initialHomeFrag).commit();

        // Check if the drawer indicator is enabled.
        if (((MobiHome) requireActivity()).toggle.isDrawerIndicatorEnabled()) {
            // Show the home back button and disable the drawer indicator.
            ((MobiHome) requireActivity()).homeBack.setVisibility(View.VISIBLE);
            ((MobiHome) requireActivity()).toggle.setDrawerIndicatorEnabled(false);
            // Try to disable the action bar's homeAsUp indicator.
            try {
                Objects.requireNonNull(((MobiHome) requireActivity()).getActionBar()).setDisplayHomeAsUpEnabled(false);
            } catch (Exception e) {
                // Log any errors that occur.
                GlobalFuncs.logError(true, Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e);
            }
        }
    }
}