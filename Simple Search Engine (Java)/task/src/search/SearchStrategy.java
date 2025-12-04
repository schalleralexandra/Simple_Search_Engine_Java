package search;

public enum SearchStrategy {
    ALL,    // Must contain all query words
    ANY,    // Must contain at least one query word
    NONE    // Must contain none of the query words
}
