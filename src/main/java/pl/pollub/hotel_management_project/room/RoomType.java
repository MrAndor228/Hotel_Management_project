package pl.pollub.hotel_management_project.room;
// SOLID – O (Open/Closed): nowy typ pokoju dodajemy jako nową wartość z limitem, np. PENTHOUSE(8).
// Metoda RoomServiceImpl.validateCapacity() nie wymaga przy tym żadnych zmian.
public enum RoomType {
    SINGLE(1),
    DOUBLE(2),
    SUITE(6);

    private final int maxCapacity;

    RoomType(int maxCapacity) {
        this.maxCapacity = maxCapacity;
    }

    public int getMaxCapacity() {
        return maxCapacity;
    }

    public boolean allowsCapacity(int capacity) {
        return capacity >= 1 && capacity <= maxCapacity;
    }
}
