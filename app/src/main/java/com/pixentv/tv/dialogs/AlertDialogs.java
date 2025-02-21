package com.pixentv.tv.dialogs;

import static com.pixentv.shared.utils.GlobalFuncs.getUserOption;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.widget.EditText;

import com.pixentv.shared.utils.AppAnalytics;
import com.pixentv.shared.utils.GlobalFuncs;
import com.pixentv.shared.utils.GlobalVars;

public class AlertDialogs {

    public static void confirmAppExit(Context context){
          Runnable yesFunc = () -> {
            new AppAnalytics(GlobalVars.EXIT_APP, null, null).start();
            try {
                Thread.sleep(500);
            }catch (Exception ignored) {}
            System.exit(1);
        };

        GlobalFuncs.getUserOption(
                context,
                DialogMessage.PAGE_DIALOG_APP_EXIT
                , null,
                yesFunc);
    }

    public static void showOptionMessage(Context context, DialogMessage msg, Runnable noBtnFunc, Runnable yesBtnFun, boolean...showImgView) {
        getUserOption(
                context,
                msg
                , noBtnFunc,
                yesBtnFun, showImgView );
    }

    public static void InputDialog(Context c, String title, String msg) {
        final EditText taskEditText = new EditText(c);
        AlertDialog dialog = new AlertDialog.Builder(c)
                .setTitle(title)
                .setMessage(msg)
                .setView(taskEditText)
                .setPositiveButton("Reset", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        String task = String.valueOf(taskEditText.getText());

                    }
                })
                .setNegativeButton("Cancel", null)
                .create();
        dialog.show();
    }
}
