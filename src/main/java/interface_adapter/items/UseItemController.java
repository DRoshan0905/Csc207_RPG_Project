package interface_adapter.items;

import use_case.use_item.UseItemInputBoundary;
import use_case.use_item.UseItemInputData;

/** Sends the chosen item and target to the use item use case. */
public class UseItemController {
    private final UseItemInputBoundary interactor;

    public UseItemController(UseItemInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void execute(String itemName, int targetIndex) {
        interactor.execute(new UseItemInputData(itemName, targetIndex));
    }
}
