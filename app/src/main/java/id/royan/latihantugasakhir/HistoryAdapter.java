package id.royan.latihantugasakhir;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetDialog;

import java.util.List;
import java.util.Locale;
import java.util.ArrayList;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.ViewHolder> {
    private List<Models.Transaction> transactionList;

    public HistoryAdapter(List<Models.Transaction> transactionList) {
        this.transactionList = transactionList;
    }

    public void updateList(List<Models.Transaction> newList) {
        transactionList = new ArrayList<>(newList);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_history, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Models.Transaction transaction = transactionList.get(position);
        String type = transaction.type == null ? "" : transaction.type;
        String amount = CurrencyFormatter.formatRupiah(transaction.amount);
        holder.tvType.setText(type);
        if (type.toLowerCase(Locale.ROOT).contains("keluar")) {
            holder.tvAmount.setText("- " + amount);
            holder.tvAmount.setTextColor(Color.RED);
        } else {
            holder.tvAmount.setText("+ " + amount);
            holder.tvAmount.setTextColor(Color.parseColor("#008000"));
        }

        Animation anim = AnimationUtils.loadAnimation(
                holder.itemView.getContext(),
                android.R.anim.fade_in
        );
        anim.setDuration(300);
        holder.itemView.startAnimation(anim);

        holder.itemView.setOnClickListener(v -> {
            BottomSheetDialog dialog = new BottomSheetDialog(v.getContext());
            View detailView = LayoutInflater.from(v.getContext())
                    .inflate(R.layout.bottom_sheet_detail, null);

            TextView tvDetailTitle = detailView.findViewById(R.id.tvDetailTitle);
            TextView tvDetailAmount = detailView.findViewById(R.id.tvDetailAmount);
            TextView tvDetailDate = detailView.findViewById(R.id.tvDetailDate);
            TextView tvDetailDesc = detailView.findViewById(R.id.tvDetailDesc);
            View btnCloseSheet = detailView.findViewById(R.id.btnCloseSheet);

            String detailType = transaction.type == null ? "" : transaction.type;
            String detailAmount = CurrencyFormatter.formatRupiah(transaction.amount);
            boolean isOutgoing = detailType.toLowerCase(Locale.ROOT).contains("keluar");

            tvDetailTitle.setText(detailType);
            tvDetailAmount.setText((isOutgoing ? "- " : "+ ") + detailAmount);
            tvDetailAmount.setTextColor(isOutgoing
                    ? Color.RED
                    : Color.parseColor("#008000"));
            tvDetailDate.setText(transaction.date == null ? "" : transaction.date);
            tvDetailDesc.setText(transaction.description == null ? "" : transaction.description);
            btnCloseSheet.setOnClickListener(closeView -> dialog.dismiss());

            dialog.setContentView(detailView);
            dialog.show();
        });
    }

    @Override
    public int getItemCount() {
        return transactionList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView tvType;
        final TextView tvAmount;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvType = itemView.findViewById(R.id.tvType);
            tvAmount = itemView.findViewById(R.id.tvAmount);
        }
    }
}
