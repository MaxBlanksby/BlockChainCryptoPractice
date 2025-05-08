package CatlinCoin;

import java.awt.image.CropImageFilter;
import java.security.KeyPair;
import java.security.PrivateKey;
import java.security.PublicKey;

public class Main {

    public static void main(String[] args) throws InterruptedException {

//        if (!CryptoRSA.hasPrivateKey("Max")) {
//            CryptoRSA.generateKeyPair("Max");
//        }

        //CryptoRSA.generateKeyPair("Max");
        //CryptoRSA.generateKeyPair("Max");
        //Address pubKey = CryptoRSA.getPublicKeyAddress("Max");
        //System.out.println(pubKey);

        Currency playCoin = new Currency("PlayCoin", "000032690B9175CB69445E119D34CA3777A2032BB9037601E18B6AC821FB42FF", 1, 10, "0001");
        Currency testCoin1 = new Currency("TestCoin1", "00048F4149FD07CB19B076567B454EA2F059039A613100BAA6056F9DB6452750", 5, 20, "001");
        Currency candyCoin = new Currency("CandyCoin", "000000004075BA47F6E3007F2064AB44031930334FF576E98EC60831F04ECC45", 1, 10, "00000001");
        candyCoin.addMiningDifficultyLevel(509, "00000006");
        //testCoin1.getBlockChain().build();
        candyCoin.getBlockChain().build();


       


        while (true) {
            candyCoin.getBlockChain().build();
            int nextHeight = candyCoin.getBlockChain().getHighestBlock().getHeight() + 1;
            System.out.println("Starting mining for block at height " + nextHeight + "...");
            Block mined = Block.mineNewBlock(candyCoin, "Max");

            if (mined != null) {
                System.out.println(" Successfully mined block " + mined.getHash() + " at height " + mined.getHeight());
            } else {
                System.out.println(" Mining/upload failed; retrying...");
            }
            Thread.sleep(5000);
        }
    }





    }



