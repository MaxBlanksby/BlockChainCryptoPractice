package CatlinCoin;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * A place for miscellaneous static utility functions.
 */

public class Utility {

    private Utility() {
    } // all methods are static, so no need to make objects of this class

    /*******************************************************************************************************
     *  Displays all of the legal transactions for a currency, in arbitrary order.
     *
     * @param currency the currency to use
     */

    static void displayAllTransactions(Currency currency) {
        System.out.println("============================================================================");
        System.out.println("================ All Transactions ==========================================");
        Map<Hash, Transaction> transactions = Network.downloadAllTransactions(currency);

        for (Transaction tx : transactions.values()) {
            tx.display();
            // or tx.displaySummary();
        }
        System.out.println("============================================================================");
    }

    /*******************************************************************************************************
     *  Displays all of the legal blocks for a currency, in arbitrary order.
     *
     * @param currency the currency to use
     */

    static void displayAllBlocks(Currency currency) {
        System.out.println("============================================================================");
        System.out.println("================ All Blocks ================================================");
        Map<Hash, Block> blocks = Network.downloadAllBlocks(currency);

        for (Block block : blocks.values()) {
            block.display();
        }
        System.out.println("============================================================================");
    }

    /*******************************************************************************************************
     * Creates and upoloads a transaction that pays money from one user to another.  This functions finds the
     * needed UTXOs and pays any leftover change back to the source.
     *
     * @param currency          the currency to use
     * @param sourceNickname    the nickname for the sender of the money
     * @param destAddressTag    the tag for the address of the receiver of the money
     * @param paymentAmount     the amount of money to pay to the receiver
     * @param fee               the fee paid to the miner for including this transaction in their block
     */

    // TODO 25: Write the payment function
    public static void payment(Currency currency, String sourceNickname, String destAddressTag, long paymentAmount, long fee) {
        BlockChain bc = currency.getBlockChain();
        bc.build();

        Address src = AddressDirectory.getAddress(sourceNickname);
        Address dst = AddressDirectory.getAddress(destAddressTag);
        long needed = paymentAmount + fee;

        List<UTXO> selected = new ArrayList<>();
        long total = 0;
        for (UTXO u : bc.utxoPool.getAllUTXOs()) {
            if (u.getDestinationAddress().equals(src)) {
                selected.add(u);
                total += u.getAmount();
                if (total >= needed) break;
            }
        }
        if (total < needed) {
            throw new IllegalArgumentException(
                    "Insufficient funds: have " + total + ", need " + needed);
        }

        int numInputs = selected.size();
        int numOutputs;
        if (total > needed) {
            numOutputs = 2;
        } else {
            numOutputs = 1;
        }

        Transaction tx = new Transaction(currency, sourceNickname, numInputs, numOutputs, fee);
        for (UTXO u : selected) {
            tx.addInput(u.getTransactionHash(), u.getCoinIndex(), u.getAmount());
        }
        tx.addOutput(dst, paymentAmount);
        long change = total - needed;
        if (change > 0) {
            tx.addOutput(src, change);
        }

        if (!tx.upload()) {
            throw new RuntimeException("Transaction upload failed: " + tx.getStatusMessage());
        }

        System.out.println("Submitted transaction: " + tx.getHash());
    }
}