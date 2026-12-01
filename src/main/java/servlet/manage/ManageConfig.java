package servlet.manage;

public record ManageConfig(String table, String idCol, String nameCol, String descCol,
                           String imageCol, String placeholderImage) {}