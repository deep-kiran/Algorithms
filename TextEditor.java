class TextEditor {
    private final StringBuilder left;
    private final StringBuilder rightReversed;

    public TextEditor() {
        left = new StringBuilder();
        rightReversed = new StringBuilder();
    }

    public void addText(String text) {
        left.append(text);
    }

    public int deleteText(int k) {
        int deleted = Math.min(k, left.length());
        left.setLength(left.length() - deleted);
        return deleted;
    }

    public String cursorLeft(int k) {
        int move = Math.min(k, left.length());
        for (int i = 0; i < move; i++) {
            char c = left.charAt(left.length() - 1);
            left.setLength(left.length() - 1);
            rightReversed.append(c);
        }
        return leftTail();
    }

    public String cursorRight(int k) {
        int move = Math.min(k, rightReversed.length());
        for (int i = 0; i < move; i++) {
            char c = rightReversed.charAt(rightReversed.length() - 1);
            rightReversed.setLength(rightReversed.length() - 1);
            left.append(c);
        }
        return leftTail();
    }

    private String leftTail() {
        int len = left.length();
        int start = Math.max(0, len - 10);
        return left.substring(start);
    }
}

/**
 * Your TextEditor object will be instantiated and called as such:
 * TextEditor obj = new TextEditor();
 * obj.addText(text);
 * int param_2 = obj.deleteText(k);
 * String param_3 = obj.cursorLeft(k);
 * String param_4 = obj.cursorRight(k);
 */
