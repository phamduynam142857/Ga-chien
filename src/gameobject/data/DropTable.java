package gameobject.data;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Bảng rơi đồ của một loại quái. Các dòng được tung xúc xắc độc lập với nhau. */
public class DropTable {

    private final List<DropEntry> entries = new ArrayList<>();

    public void add(DropEntry e) { entries.add(e); }

    public List<DropEntry> getEntries() { return Collections.unmodifiableList(entries); }

    public boolean isEmpty() { return entries.isEmpty(); }
}
