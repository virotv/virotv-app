package com.castify.tv.pages;

import static com.castify.shared.utils.GlobalVars.allVideos;
import static com.castify.shared.utils.GlobalVars.cwSPref;
import static com.castify.shared.utils.GlobalVars.myListSPref;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.OptIn;
import androidx.core.content.ContextCompat;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.media3.common.util.UnstableApi;

import android.os.Handler;
import android.text.method.ScrollingMovementMethod;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import com.annimon.stream.Stream;
import com.castify.R;
import com.castify.shared.models.Analytics;
import com.castify.shared.models.ParentalControl;
import com.castify.shared.models.PlayList;
import com.castify.shared.models.VideoCard;
import com.castify.shared.utils.DataOrganizer;
import com.castify.shared.utils.GlobalFuncs;
import com.castify.shared.utils.GlobalVars;
import com.castify.shared.utils.PlayerUtils;
import com.castify.tv.activities.TVHome;
import com.castify.tv.activities.TVPlayerActivity;
import com.castify.tv.utils.TVDynamicViews;
import com.castify.tv.utils.TVUtils;

import java.util.List;

public class DetailsPage extends Fragment {

    private VideoCard mViewModel;

    private TextView detailsTitle, detailsDesc, detailsDescOther;
    private Button watchNow, seasons, addToList, trailer;
    private ImageView details_bg;
    VideoCard videoCard;
    PlayList playList;
    String playListId;
    boolean isDirectPlay;
    String playlistId;
    private final ActivityResultLauncher<Intent> activityLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == Activity.RESULT_OK) {
                    Intent data = result.getData();
                    if (data != null) {
                        Bundle bundle = data.getExtras();
                        if (bundle != null) {
                            String videoId = bundle.getString(GlobalVars.selectedVideoToPlayTag);;
                            String playlistId = bundle.getString(GlobalVars.playlist);;
                            playList = DataOrganizer.getAPlaylist(playlistId);
                            videoCard = null;
                            if ( playList != null) {
                                List<VideoCard> playlistVideos = DataOrganizer.getPlayListVideos(playList);
                                videoCard = Stream.of(playlistVideos).filter(v -> v.getId().equals(videoId)).findFirst().orElse(null);
                            }
                            if (videoCard == null) {
                                videoCard = DataOrganizer.getAVideoContent(videoId);
                            }
                            setDetails();
                        } else {
                            videoCard = data.getExtras().getParcelable(GlobalVars.selectedVideoToPlayTag);
                            setDetails();
                        }
                    }
                }
            });

    public static DetailsPage newInstance(VideoCard videoCard, String playlistId, boolean...isDirectPlay) {
        DetailsPage dp = new DetailsPage();
        Bundle args = new Bundle();
        args.putParcelable(GlobalVars.selectedVideoToPlayTag, videoCard);
        if (isDirectPlay.length > 0) {
            args.putBoolean(GlobalVars.isDirectPlayTag, isDirectPlay[0]);
        }
        if ( playlistId != null){
            args.putString(GlobalVars.playlist, playlistId);
        }
        dp.setArguments(args);
        return dp;
    }

    public static DetailsPage newInstance(VideoCard videoCard, PlayList playlist, String playlistId, boolean...isDirectPlay) {
        DetailsPage dp = new DetailsPage();
        Bundle args = new Bundle();
        args.putParcelable(GlobalVars.selectedVideoToPlayTag, videoCard);
        if (isDirectPlay.length > 0) {
            args.putBoolean(GlobalVars.isDirectPlayTag, isDirectPlay[0]);
        }
        dp.setArguments(args);
        return dp;
    }

    @OptIn(markerClass = UnstableApi.class) @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_details_page, container, false);
        view.setVisibility(View.INVISIBLE);
        Analytics.navigation(Analytics.NavEvents.PAGE_DETAILS);
        getVideoDetails(view);
        // Access the elements in the layout
        detailsTitle = view.findViewById(R.id.details_title);
        detailsDesc = view.findViewById(R.id.details_desc);
        detailsDescOther = view.findViewById(R.id.details_desc_other);
        watchNow = view.findViewById(R.id.watchNow);
        seasons = view.findViewById(R.id.seasons);
        addToList = view.findViewById(R.id.addToList);
        trailer = view.findViewById(R.id.trailer);
        details_bg = view.findViewById(R.id.details_bg);
        detailsTitle.setMovementMethod(new ScrollingMovementMethod());
        detailsDesc.setOnFocusChangeListener((view1, hasFocus) -> {
            if (hasFocus) {
                detailsDesc.setBackground(ContextCompat.getDrawable(requireContext(), R.drawable.textview_border_focused));
            } else {
                detailsDesc.setBackground(null);
            }
        });
        addToList.setOnClickListener(view1 -> {
            manageFav(true);
        });
        if (videoCard.getCwPos() > 0) {
            watchNow.setText(R.string.resume);
        }
        watchNow.setOnFocusChangeListener((view12, hasFocus) -> {
            if (hasFocus) {
//                watchNow.setBackground(ContextCompat.getDrawable(requireContext(), R.drawable.rounded_button));
                watchNow.setTextColor(Color.BLACK);
            } else {
//                watchNow.setBackground(ContextCompat.getDrawable(requireContext(), R.drawable.rounded_button_grey));
                watchNow.setTextColor(Color.WHITE);

            }
        });

        watchNow.setOnClickListener(view13 -> {
            Analytics.click(Analytics.ClickEvents.CLICK_WATCH_NOW, Analytics.NavEvents.PAGE_DETAILS);
            TVDynamicViews.playVid(requireContext(), activityLauncher, videoCard, null, playlistId, null, null, null);
        });

        seasons.setOnClickListener(view13 -> {
            Analytics.click(Analytics.ClickEvents.CLICK_SEASONS, Analytics.NavEvents.PAGE_DETAILS);
        });

        trailer.setOnClickListener(view13 -> {
            Analytics.click(Analytics.ClickEvents.CLICK_TRAILER, Analytics.NavEvents.PAGE_DETAILS);
        });

        TVUtils.setOnFocusBtn(requireContext(),seasons);
        TVUtils.setOnFocusBtn(requireContext(),addToList);
        TVUtils.setOnFocusBtn(requireContext(),trailer);
        watchNow.requestFocus();
        setDetails();
        return view;
    }


    void manageFav(boolean isAction) {
        if (isAction) {
            if (PlayerUtils.containsKeyInPref(myListSPref, videoCard.getId())) {
                Analytics.click(Analytics.ClickEvents.CLICK_REMOVE_FAVOURITES, Analytics.NavEvents.PAGE_DETAILS);
                PlayerUtils.deleteContentFromPrefByKey(myListSPref, videoCard.getId());
            } else {
                Analytics.click(Analytics.ClickEvents.CLICK_ADD_FAVOURITES, Analytics.NavEvents.PAGE_DETAILS);
                PlayerUtils.addContentToPrefWithTimeKeys(myListSPref, videoCard.getId());
            }
            new Handler().postDelayed(()->manageFav(false), 100);
        }
        else {
            if (PlayerUtils.containsKeyInPref(myListSPref, videoCard.getId())) {
                addToList.setCompoundDrawablesWithIntrinsicBounds(ContextCompat.getDrawable(requireContext(), R.drawable.baseline_playlist_remove_24), null, null, null);
                addToList.setText(R.string.remove_from_favourites);
            } else {
                addToList.setCompoundDrawablesWithIntrinsicBounds(ContextCompat.getDrawable(requireContext(), R.drawable.baseline_add_box_24), null, null, null);
                addToList.setText(R.string.add_to_favourites);
            }
        }
    }

    void getVideoDetails(View view) {
        if (getArguments() != null) {
            videoCard = getArguments().getParcelable(GlobalVars.selectedVideoToPlayTag);
            isDirectPlay = getArguments().getBoolean(GlobalVars.isDirectPlayTag);
            playlistId = getArguments().getString(GlobalVars.playlist);
            int milisecs = 0;
            if (isDirectPlay) {
                milisecs = 1000;
                TVDynamicViews.playVid(requireContext(), activityLauncher, videoCard, null, playlistId, null, null);
            }
            new Handler().postDelayed(()->{
                if (requireContext() instanceof TVHome && ((TVHome)requireActivity()).menuBarPanel != null) {
                    ((TVHome)requireActivity()).menuBarPanel.setVisibility(View.VISIBLE);
                }
                view.setVisibility(View.VISIBLE);
            }, milisecs);
        }
    }
    @OptIn(markerClass = UnstableApi.class) void setDetails() {

        if (videoCard == null) return;

        detailsTitle.setText(videoCard.getTitle());
        if (!videoCard.getDescription().isEmpty()) {
            detailsDesc.setText(videoCard.getDescription());
            detailsDesc.setMovementMethod(new ScrollingMovementMethod());
        } else {
            detailsDesc.setVisibility(View.INVISIBLE);
        }

        String otherDetails = "";
        // Load and set the parental control image if available
        if (videoCard.getParental_control() != null && !videoCard.getParental_control().isEmpty()) {
            ParentalControl parentalControl = videoCard.getParental_control().get(0);
            otherDetails += parentalControl.getTitle();
        }

        if (!otherDetails.isEmpty()) {
            otherDetails +=  "  •  ";
        }

        if (videoCard.getVideoDuration() != null) {
           otherDetails += GlobalFuncs.formatDuration(Integer.parseInt(videoCard.getVideoDuration()) );
        }
        detailsDescOther.setText(otherDetails);
        GlobalFuncs.loadImage(videoCard.getThumbnail(), getContext(), details_bg);
        manageFav(false);

    }
}