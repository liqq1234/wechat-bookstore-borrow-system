const storage = {
    set(key, value) {
        localStorage.setItem(key, JSON.stringify(value));
    },
    get(key) {
        const val = localStorage.getItem(key);
        if (!val) return "";
        return val.replace(/^"|"$/g, '');
    },
    getObj(key) {
        const val = localStorage.getItem(key);
        return val ? JSON.parse(val) : null;
    },
    remove(key) {
        localStorage.removeItem(key);
    },
    clear() {
        localStorage.clear();
    }
}
export default storage;
