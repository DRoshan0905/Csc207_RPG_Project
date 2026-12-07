package use_case.use_item;

/** Output boundary for a used item or the reason it could not be used. */
public interface UseItemOutputBoundary {
    void prepareSuccessView(UseItemOutputData outputData);

    void prepareFailView(String error);
}
