/*
 * Projet : GarageManager
 * Fichier : InfoAdapter.java
 * Description : Adapter simple (titre, détails, badge) utilisé par les listes Stock et Employés.
 * Responsable(s) :
 * - Braitit Houssam
 */
package com.emsi.garagemanager;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import java.util.ArrayList;

public class InfoAdapter extends ArrayAdapter<InfoAdapter.Row> {

    // Une ligne de la liste ; badge vaut null s'il n'y a pas de badge
    public static class Row {
        final String title;
        final String details;
        final String badge;
        final int badgeBackground;

        public Row(String title, String details, String badge, int badgeBackground) {
            this.title = title;
            this.details = details;
            this.badge = badge;
            this.badgeBackground = badgeBackground;
        }
    }

    public InfoAdapter(Context context) {
        super(context, R.layout.list_item_info, new ArrayList<Row>());
    }

    // Ajoute une ligne pour un mouvement : badge vert (+) ou orange (-)
    public void addMovement(StockMovement movement) {
        int quantity = movement.getQuantity();
        add(new Row(
                getContext().getString(R.string.movement_title,
                        movement.getType(), movement.getPartName()),
                getContext().getString(R.string.movement_details,
                        movement.getDateTime(), movement.getReason(), movement.getEmployeeName()),
                quantity > 0 ? "+" + quantity : String.valueOf(quantity),
                quantity > 0 ? R.drawable.bg_status_done : R.drawable.bg_status_in_progress));
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        View rowView = convertView;
        if (rowView == null) {
            rowView = LayoutInflater.from(getContext())
                    .inflate(R.layout.list_item_info, parent, false);
        }

        Row row = getItem(position);
        TextView tvTitle = rowView.findViewById(R.id.tvInfoTitle);
        TextView tvDetails = rowView.findViewById(R.id.tvInfoDetails);
        TextView tvBadge = rowView.findViewById(R.id.tvInfoBadge);

        tvTitle.setText(row.title);
        tvDetails.setText(row.details);
        if (row.badge == null) {
            tvBadge.setVisibility(View.GONE);
        } else {
            tvBadge.setVisibility(View.VISIBLE);
            tvBadge.setText(row.badge);
            tvBadge.setBackgroundResource(row.badgeBackground);
        }
        return rowView;
    }
}
