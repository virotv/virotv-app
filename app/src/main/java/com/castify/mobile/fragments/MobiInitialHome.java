package com.castify.mobile.fragments;

import static com.castify.shared.utils.GlobalVars.smallScreen;
import static com.castify.shared.utils.GlobalVars.tabletScreen;
import static com.castify.shared.utils.GlobalVars.xlargeScreen;

import android.content.Intent;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.Rect;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.content.res.AppCompatResources;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.constraintlayout.widget.Guideline;
import androidx.core.widget.NestedScrollView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.applovin.mediation.ads.MaxAdView;
import com.bosphere.fadingedgelayout.FadingEdgeLayout;
import com.castify.R;
import com.castify.mobile.activities.AllCategories;
import com.castify.mobile.activities.MobiHome;
import com.castify.mobile.activities.MobiPlayVideo;
import com.castify.mobile.adapters.CategoryAdapter;
import com.castify.mobile.adapters.MobileVideosRowAdapter;
import com.castify.mobile.adapters.PlayerVideosAdapter;
import com.castify.mobile.adapters.SearchableVideosAdapter;
import com.castify.mobile.utils.ApplovinSDK;
import com.castify.mobile.utils.MobiDynamicViews;
import com.castify.mobile.utils.MobileUtils;
import com.castify.shared.models.PageModel;
import com.castify.shared.models.PlayList;
import com.castify.shared.models.VideoCard;
import com.castify.shared.models.graphics.PageGraphics;
import com.castify.shared.utils.AppAnalytics;
import com.castify.shared.utils.DataOrganizer;
import com.castify.shared.utils.DeviceUtils;
import com.castify.shared.utils.Dimens;
import com.castify.shared.utils.ExtraLayout;
import com.castify.shared.utils.GlobalFuncs;
import com.castify.shared.utils.GlobalVars;
import com.castify.shared.utils.Graphics;
import com.castify.shared.utils.WrapContentLinearLayoutManager;
import com.castify.tv.utils.ColorCircleDrawable;
import com.connectsdk.service.capability.MediaPlayer;
import com.github.pedrovgs.DraggablePanel;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Random;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link MobiInitialHome#newInstance} factory method to
 * create an instance of this fragment.
 */
public class MobiInitialHome extends Fragment implements CategoryAdapter.OnCatListener, PlayerVideosAdapter.OnVideoClickLister, SearchableVideosAdapter.OnVideoClickLister, MobileVideosRowAdapter.onVideoCardClick {
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";
    RecyclerView videoListRecyclerView;
    RecyclerView categoryListRecyclerView;
    PageGraphics pageGraphics;
    private PageModel pageModel;
    List<PlayList> pageCategories = new ArrayList<>();
    final Map<Integer, Map<PlayList, List<VideoCard>>> loadedCategories = new HashMap<>(); // caches categories that has been loaded
    PlayList pageContainer;
    CategoryAdapter categoryAdapter;
    ImageView  detailedBackground;
    TextView mobileDVVideoTitle, mobileDVideoDescription;
    LinearLayout mobiHomePageVideoStatistics;
    FadingEdgeLayout mobileDetailedBackgroundHolder;
    ConstraintLayout rootConstraintLy, mobileDetailedBackgroundLayout;
    Guideline defaultDetailedViewGl,  videoRVGl, playBtnGlPortrait;
    NestedScrollView rootLayout;
    ImageButton detailedPlayBtn;

    DraggablePanel draggablePanel;
    boolean topBgIsSet; // Controls the background color of the homepage during scrolling
    boolean toolBarBgDownSet, toolBarBgUpSet = true;
    VideoCard detailedViewVideo =  null;
    PlayList detailedViewPlaylist =  null;
    View parentView;


    //Video Details on the dialog
    public  ConstraintLayout videoDetailsDialog;
    public ImageView thumbnailImage, mobiHomeBg;
    public TextView videoTitle, videoDesc;
    public LinearLayout videoStatisticsHolder, dialogHolder;
    ;
    public VideoCard selectedVideoCard;
    public PlayList selectedPlaylist;

    public List<VideoCard> selectedVideoRelated = new ArrayList<>();

    boolean is_a_cat;

    public MobiInitialHome() {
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
    public static MobiInitialHome newInstance(String param1, String param2) {
        MobiInitialHome fragment = new MobiInitialHome();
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
            String mParam1 = getArguments().getString(ARG_PARAM1);
            String mParam2 = getArguments().getString(ARG_PARAM2);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.mobile_activity_home_initial_frag_page, container, false);
        videoListRecyclerView = view.findViewById(R.id.videoListRecyclerView);
        categoryListRecyclerView = view.findViewById(R.id.categoryListRecyclerView);
        detailedBackground = view.findViewById(R.id.detailedBackground);
        mobiHomePageVideoStatistics = view.findViewById(R.id.mobiHomePageVideoStatistics);
        mobileDVVideoTitle = view.findViewById(R.id.mobileDVVideoTitle);
        mobileDVideoDescription = view.findViewById(R.id.mobileDVideoDescription);
        defaultDetailedViewGl = view.findViewById(R.id.defaultDetailedViewGl);
        mobileDetailedBackgroundHolder = view.findViewById(R.id.mobileDetailedBackgroundHolder);
        videoRVGl = view.findViewById(R.id.videoRVGl);
        playBtnGlPortrait = view.findViewById(R.id.playBtnGlPortrait);
        rootLayout = view.findViewById(R.id.rootLayout);
        mobileDetailedBackgroundLayout = view.findViewById(R.id.mobileDetailedBackgroundLayout);
        rootConstraintLy = view.findViewById(R.id.rootConstraintLy);
        detailedPlayBtn = view.findViewById(R.id.detailedPlayBtn);
        mobiHomeBg = view.findViewById(R.id.mobiHomeBg);
        dialogHolder = view.findViewById(R.id.dialogHolder);
        parentView = view;
        detailedPlayBtn.setBackground(new ColorCircleDrawable(GlobalVars.playPauseBtnColor));


        ExtraLayout layoutManager = new ExtraLayout(getActivity());
        layoutManager.setOrientation(LinearLayoutManager.VERTICAL);
        layoutManager.setExtraLayoutSpace(2 *   DeviceUtils.getScreenHeight(requireContext()));
        videoListRecyclerView.setLayoutManager(layoutManager);
        videoListRecyclerView.setNestedScrollingEnabled(false);

        mobileDetailedBackgroundHolder.setFadeEdges(false, true, true, false);
        mobileDetailedBackgroundHolder.setFadingEdgeLength(30);
        mobileDetailedBackgroundHolder.setFadeSizes(0, 0, 700, 0);
        mobileDetailedBackgroundHolder.setBackgroundColor(Color.BLACK);

        view.setBackgroundColor(Color.BLACK);
        topBgIsSet = true;
        rootLayout.setOnScrollChangeListener((NestedScrollView.OnScrollChangeListener) (v, scrollX, scrollY, oldScrollX, oldScrollY) -> {
            if (scrollY >= 5) {
                if (!toolBarBgDownSet) {
                    if (requireActivity() instanceof  MobiHome) {
                        ((MobiHome) requireActivity()).homeToolBar.setBackground(AppCompatResources.getDrawable(requireContext(), R.drawable.screen_shadow));
                    }

                    if (requireActivity() instanceof  AllCategories) {
                        ((AllCategories) requireActivity()).allCategoriesToolbar.setBackground(AppCompatResources.getDrawable(requireContext(), R.drawable.screen_shadow));
                    }
                    toolBarBgDownSet = !toolBarBgDownSet;
                    toolBarBgUpSet = !toolBarBgUpSet;
                }
            } else {
                if (!toolBarBgUpSet) {
                    if (requireActivity() instanceof  MobiHome) {
                        ((MobiHome) requireActivity()).homeToolBar.setBackground(null);
                    }

                    if (requireActivity() instanceof  AllCategories) {
                        ((AllCategories) requireActivity()).allCategoriesToolbar.setBackground(null);
                    }
                    toolBarBgUpSet = !toolBarBgUpSet;
                    toolBarBgDownSet = !toolBarBgDownSet;
                }
            }


            if (mobileDetailedBackgroundLayout != null) {
                Rect scrollBounds = new Rect();
                rootLayout.getHitRect(scrollBounds);
                if (mobileDetailedBackgroundLayout.getLocalVisibleRect(scrollBounds)) {
                    // Top view visible on view
                    if (!topBgIsSet) {
                        mobiHomeBg.setVisibility(View.INVISIBLE);
                        topBgIsSet = true;
                    }
                } else {
                    // Top view invisible on view
                    if (topBgIsSet) {
                        mobiHomeBg.setVisibility(View.VISIBLE);
                        topBgIsSet = false;
                    }
                }
            }
        });


        ApplovinSDK.applovinBannerAd( requireActivity(), view.findViewById(R.id.maxBannerAdHolder), GlobalVars.AdPoints.on_page_click);
        detailedPlayBtn.setOnClickListener(v -> {
            if (detailedViewVideo != null) {
                MobileUtils.playVideo(getContext(), detailedViewPlaylist, null, detailedViewVideo, pageModel);
//                ((MobiHome)requireActivity()).playerBackend.playVideoX(detailedViewVideo);
            }
        });
        GlobalFuncs.loadImage(GlobalFuncs.getPageBg(pageModel), getContext(), mobiHomeBg);
        organizeData();
        configuration(getResources().getConfiguration().orientation);
        return view;
    }


    /**
     * Handles configuration changes.
     * @param newConfig The new configuration.
     */
    @Override
    public void onConfigurationChanged(@NonNull Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        configuration(newConfig.orientation);
    }

    /**
     * Organizes and prepares data for display in the fragment.
     * This method retrieves data from arguments, organizes videos by playlist, andhandles different scenarios based on whether it's a category view or a regular page view.
     */
    public void organizeData() {
        Map<PlayList, List<VideoCard>> videos = new HashMap<>();
        try {
            Bundle bundle = getArguments();
            if (bundle != null) {
                is_a_cat = bundle.getBoolean("is_a_cat");
                List<PlayList> pageContainers;
                if (is_a_cat) {
                    int pageTypeId =  bundle.getInt(GlobalVars.currentPageModelTag);
                    String categoryId =  bundle.getString(GlobalVars.currentPlayListTag);
                    PlayList category = DataOrganizer.getCategory(categoryId);
                    videos = DataOrganizer.bindCategoryPlaylistVideos(category);
                    pageModel = DataOrganizer.getPage(null, null, pageTypeId, -1);
                } else {
                    int pageId = bundle.getInt(GlobalVars.currentPageID);
                    Log.e("Step1", pageId+"");
                    //Check if page has categories
                    pageModel = DataOrganizer.getPage(null, null, pageId, pageId);
                    if (pageModel != null) {
                        // support channels with pages
                        pageContainers = DataOrganizer.getPageContainer(pageModel.getPage_id());
                        Log.e("Step2", pageContainers.size()+"");
                        if (!pageContainers.isEmpty()) {
                            if (pageContainers.size() == 1) {
                                pageContainer = pageContainers.get(0);
                                List<PlayList> containerCategories = DataOrganizer.getPageChildCategories(pageContainer);
                                if (!containerCategories.isEmpty()) {
                                    pageCategories = containerCategories;
                                } else {
                                    pageCategories = DataOrganizer.getPageCategories(pageModel);
                                }

                                if (!pageCategories.isEmpty()) {
                                    pageGraphics = Graphics.getPageGraphics(pageModel);
                                    categoryAdapter = new CategoryAdapter(requireContext(), pageCategories, pageContainer.getKeyword(), this);
                                    LinearLayoutManager linearLayoutManager = new WrapContentLinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false);
                                    categoryListRecyclerView.setLayoutManager(linearLayoutManager);
                                    categoryListRecyclerView.setAdapter(categoryAdapter);
                                    PlayList firstPlayList = pageCategories.get(0);
                                    pageGraphics = Graphics.getPageGraphics(pageModel);
                                    videos = DataOrganizer.bindCategoryPlaylistVideos(firstPlayList);
                                } else {
                                    videos = DataOrganizer.bindPagePlaylistVideos(pageModel);
                                }
                            }
                        } else {
                            if (pageModel != null && pageModel.getPlaylists() != null && pageModel.getPlaylists().length > 0) {
                                videos = DataOrganizer.bindPagePlaylistVideos(pageModel);
                            }
                        }
                    }
                }


            }
        }  catch (Exception e) {
            GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
        }
        if (videos.isEmpty()) {
            Log.e("Step3", videos.size()+"");
            videos = DataOrganizer.bindAllPlaylistVideos();
        }
        loadVideos(videos);
    }


    /**
     * Loads and displays videos in the RecyclerView based on the provided data.
     * @param videos A map of playlists and theirassociated video cards.
     */
    void loadVideos(Map<PlayList, List<VideoCard>> videos) {
        try {
            try {
                PlayList myList =  com.annimon.stream.Stream.of(videos.keySet()).filter(playList -> playList != null && String.valueOf(playList.getFeature_client()).equals("my_list")).findFirstOrElse(null);
                if (myList != null) {
                    videos.remove(myList);
                }
            } catch (Exception e) {
                GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
            }

            if ( videos.size() > 1) {
                MobileVideosRowAdapter videosRowAdapter = new MobileVideosRowAdapter(getContext(), videos, this);
                videoListRecyclerView.setAdapter(videosRowAdapter);
            } else {
                if (!videos.entrySet().isEmpty()) {
                    SearchableVideosAdapter searchableVideosAdapter = new SearchableVideosAdapter(getContext(), this, pageModel, videos.entrySet().iterator().next().getValue(), null);
                    videoListRecyclerView.setAdapter(searchableVideosAdapter);
                }
            }
            setDetailedView( videos);

        } catch (Exception e) {
            GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
        }
    }


    /**
     * Handles category click events.
     * @param pos The position of the clicked category.
     * @param view The view representing the clicked category.
     * @param isSelected Indicates whether the category is currently selected.
     */
    @Override
    public void OnCatClickListener(int pos, View view, boolean isSelected) {
        try {
            if (pos == 5) {
                Intent intent = new Intent(getContext(), AllCategories.class);
                intent.putExtra(GlobalVars.currentPageModelTag, pageModel);
                startActivity(intent);
            } else {
                requireActivity().runOnUiThread(()-> {
                    if (pos >= pageCategories.size() || pageCategories.size() == 0) {
                        return;
                    }
                    Map<PlayList, List<VideoCard>> categoryVideos = loadedCategories.get(pos); // this is load the categories a little faster
                    if (categoryVideos == null || categoryVideos.size() == 0) {
                        PlayList selectedCategory = pageCategories.get(pos);
                        categoryVideos = DataOrganizer.bindCategoryPlaylistVideos(selectedCategory);
                        loadedCategories.put(pos, categoryVideos);
                    }
                    loadVideos(categoryVideos);
                });
            }

        } catch (Exception e) {
            GlobalFuncs.logError(true,  Objects.requireNonNull(new Object() {}.getClass().getEnclosingMethod()), e );
        }
    }


    /**
     * Sets the detailed view based on the provided data.
     * @param videos A map of playlists and their associated video cards.
     */
    public void setDetailedView(Map<PlayList, List<VideoCard>> videos) {
        if (videos.size() == 0) {
            return;
        }
        // load detailed view
        Random rn = new Random();
        Map.Entry<PlayList, List<VideoCard>>  detailedEntrySet = videos.entrySet().iterator().next();
        if (detailedEntrySet != null) {
            if (detailedEntrySet.getValue() != null) {
                detailedViewPlaylist = detailedEntrySet.getKey();
                List<VideoCard> videoCards =  detailedEntrySet.getValue();
                if (videoCards.size() > 0) {
                    int randomVid = rn.nextInt(videoCards.size());
                    if (randomVid < videoCards.size()) {
                        detailedViewVideo = videoCards.get(randomVid);
                    }

                }
            }
        }


        if (detailedViewVideo != null) {
            GlobalFuncs.loadImage(detailedViewVideo.getThumbnail(), getContext(), detailedBackground);
            mobileDVVideoTitle.setText(detailedViewVideo.getTitle());
            mobileDVideoDescription.setText(detailedViewVideo.getDescription());
            GlobalFuncs.showVideoStatistics(getContext(), detailedViewVideo, mobiHomePageVideoStatistics);
//            videoRVGl.setGuidelinePercent(0.5f);
        } else {
            // Remove the top video if its not available
            mobileDetailedBackgroundLayout.setVisibility(View.GONE);
        }
    }


    /**
     * Configures the screen layout based on the screen orientation.
     */
    void configureScreens() {
        if (true) {
            switch (GlobalFuncs.getScreenWidth(requireContext())) {
                // configure tablet
                case tabletScreen:
                    defaultDetailedViewGl.setGuidelinePercent(.1f);
                    break;
                // configure large screens
                case xlargeScreen:
                    defaultDetailedViewGl.setGuidelinePercent(.09f);
                    break;
                // configure tablet
                case smallScreen:
                    defaultDetailedViewGl.setGuidelinePercent(.07f);
                    break;
            }
        }
    }


    /**
     * Configures the screen layout based on the screen orientation.
     * @param orientation The current screen orientation.
     */
    void configuration(int orientation) {

        int screenHeight = Resources.getSystem().getDisplayMetrics().heightPixels;
//        if (pageContainer != null) {
            if (orientation == Configuration.ORIENTATION_LANDSCAPE) {
               playBtnGlPortrait.setGuidelinePercent((float) 0.22);
                mobileDVideoDescription.setMaxLines(2);
                configureScreens();
            } else if (orientation == Configuration.ORIENTATION_PORTRAIT) {
                playBtnGlPortrait.setGuidelinePercent((float) 0.3);
                mobileDVideoDescription.setMaxLines(3);
            }

        videoRVGl.setGuidelineBegin(Dimens.getCustomScreenHeight(65));
        defaultDetailedViewGl.setGuidelineBegin(Dimens.getCustomScreenHeight(75));

        // Display page categories if they exist
        if (pageCategories.size() > 0) {
            categoryListRecyclerView.setAdapter(categoryAdapter);
            categoryListRecyclerView.setVisibility(View.VISIBLE);
            mobileDetailedBackgroundLayout.setVisibility(View.GONE);
            GlobalFuncs.loadImage(GlobalFuncs.getPageBg(pageModel), getContext(), mobiHomeBg);
            topBgIsSet = false;
            if (orientation == Configuration.ORIENTATION_LANDSCAPE) {
                videoRVGl.setGuidelineBegin( Dimens.getCustomScreenHeight( 50));
                defaultDetailedViewGl.setGuidelineBegin( Dimens.getCustomScreenHeight(40));
            } else if (orientation == Configuration.ORIENTATION_PORTRAIT) {
                videoRVGl.setGuidelineBegin(Dimens.getCustomScreenHeight(35));
                defaultDetailedViewGl.setGuidelineBegin(Dimens.QUARTER_SCREEN_SCREEN_HEIGHT + 20);
            }
        }
    }


    /**
     * Tracks the screen view in the app analytics.
     */
    @Override
    public void onResume() {
        super.onResume();
        AppAnalytics.trackScreens(requireContext(), pageModel);
    }

    /**
     * Handles video click events.
     * @param position The position of the clicked video.
     * @param view The view representing the clicked video.
     * @param videoCard The video card associated with the clicked video.
     */
    @Override
    public void OnClickVideoLister(int position, View view, VideoCard videoCard) {
        PlayList playList = GlobalFuncs.getAVideoPlaylist(videoCard);
        selectedVideoRelated = DataOrganizer.getPlayListVideos(playList);
        selectedVideoCard = videoCard;
        selectedPlaylist = playList;
        ArrayList<Runnable> funcs = new ArrayList<>();
        funcs.add(null);
        funcs.add(this::organizeData);
        MobiDynamicViews.videoInfoDialog(requireContext(), requireView(), selectedPlaylist, selectedVideoCard,  selectedVideoRelated, pageModel, funcs);
    }

    /**
     * Handles video selection events.
     * @param position The position of the selected video.
     * @param view The view representing the selected video.
     * @param relatedVideos A list of related videos.
     * @param videoCard The video card associated with the selected video.
     * @param playList The playlist associated with the selected video.
     */
    @Override
    public void onVideoSelected(int position, View view, List<VideoCard> relatedVideos, VideoCard videoCard, PlayList playList) {
        if (videoCard != null) {
            selectedVideoRelated = relatedVideos;
            selectedVideoCard = videoCard;
            selectedPlaylist = playList;
            ArrayList<Runnable> funcs = new ArrayList<>();
            funcs.add(null);
            funcs.add(this::organizeData);
            MobiDynamicViews.videoInfoDialog(getContext(), requireView(), selectedPlaylist, selectedVideoCard,  selectedVideoRelated, pageModel, funcs);
        }
    }
}