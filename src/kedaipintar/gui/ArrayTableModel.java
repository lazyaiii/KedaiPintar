package kedaipintar.gui;

import javax.swing.table.AbstractTableModel;

/**
 * Feeds a JTable straight from a plain 2D array (Object[row][column]) - no collections needed.
 * Each screen builds the 2D array from our Product[] / Sale[] / Expense[] arrays.
 * Explained in the video by: Arisya
 */
public class ArrayTableModel extends AbstractTableModel {
    private final String[] columns;
    private Object[][] rows;

    public ArrayTableModel(String[] columns) {
        this.columns = columns;
        this.rows = new Object[0][columns.length];
    }

    /** Replace all rows and redraw the table. */
    public void setRows(Object[][] rows) {
        this.rows = rows;
        fireTableDataChanged();
    }

    @Override public int getRowCount() { return rows.length; }
    @Override public int getColumnCount() { return columns.length; }
    @Override public String getColumnName(int c) { return columns[c]; }
    @Override public Object getValueAt(int r, int c) { return rows[r][c]; }
    @Override public boolean isCellEditable(int r, int c) { return false; }   // tables are read-only
}
