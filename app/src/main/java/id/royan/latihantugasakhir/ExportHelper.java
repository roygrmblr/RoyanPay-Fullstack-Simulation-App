package id.royan.latihantugasakhir;

import android.content.Context;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

public final class ExportHelper {
    private ExportHelper() {
    }

    public static void exportTransactionsToFile(
            Context context,
            List<Models.Transaction> transactions
    ) {
        try {
            JSONArray array = new JSONArray();
            for (Models.Transaction transaction : transactions) {
                JSONObject object = new JSONObject();
                object.put("type", transaction.type);
                object.put("amount", transaction.amount);
                object.put("description", transaction.description);
                object.put("date", transaction.date);
                array.put(object);
            }

            File exportDirectory = context.getExternalFilesDir(null);
            if (exportDirectory == null) {
                throw new IOException("Folder penyimpanan aplikasi tidak tersedia");
            }
            File file = new File(exportDirectory, "royanpay_backup.json");
            try (FileOutputStream output = new FileOutputStream(file)) {
                output.write(array.toString().getBytes(StandardCharsets.UTF_8));
            }
            Toast.makeText(
                    context,
                    "Backup berhasil! Disimpan di: " + file.getAbsolutePath(),
                    Toast.LENGTH_LONG
            ).show();
        } catch (JSONException | IOException e) {
            Toast.makeText(
                    context,
                    "Gagal backup: " + e.getMessage(),
                    Toast.LENGTH_LONG
            ).show();
        }
    }
}
