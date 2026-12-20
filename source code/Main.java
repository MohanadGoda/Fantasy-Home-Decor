import java.util.*;
import java.io.*;
import java.time.*;    
import java.time.format.DateTimeFormatter;

public class Main
{
    public static void main(String[] args)
    {
        new StartSystem();
    }
}

class StartSystem
{
    private DataManagement data = new DataManagement();
    private Admin admin = new Admin(data);
    private Login login = new Login(data, admin);
    private Competition competition = new Competition(data);
    private MenuSystem menus = new MenuSystem(login, admin, data, competition);

    public StartSystem()
    {
        data.loadAllDataFromFiles();
        menus.startMainMenu();
        DataManagement.input.close();
    }
}
class DataManagement
{
    public static final Scanner input = new Scanner(System.in);

    public SinglyLinkedList allUsers = new SinglyLinkedList();
    public SinglyLinkedList allPlayers = new SinglyLinkedList();
    public SinglyLinkedList allStores = new SinglyLinkedList();
    public SinglyLinkedList transactionsHistory = new SinglyLinkedList();
    public Auction currentAuction;


    private SinglyLinkedList splitDataLine(String dataLine, String delimiter)
    {
        SinglyLinkedList splittedLine = new SinglyLinkedList();
        String word = "";

        int position = dataLine.indexOf(delimiter);

        while(position != -1)
        {
            word = dataLine.substring(0, position);

            if (!word.trim().isEmpty())
                splittedLine.append(word);

            dataLine = dataLine.substring(position + delimiter.length());
            position = dataLine.indexOf(delimiter);
        }

        if (!dataLine.trim().isEmpty())
            splittedLine.append(dataLine);

        return splittedLine;
    }


    private User convertDataLineToUser(SinglyLinkedList splittedLine)
    {
        User user = new User();

        user.setId(Integer.parseInt((String)splittedLine.getItem(0)));
        user.setUsername((String)splittedLine.getItem(1));
        user.setPassword((String)splittedLine.getItem(2));

        return user;
    }
    private Player convertDataLineToPlayer(SinglyLinkedList splittedLine)
    {
        Player player = new Player();

        player.setId(Integer.parseInt((String)splittedLine.getItem(0)));
        player.setUsername((String)splittedLine.getItem(1));
        player.setPassword((String)splittedLine.getItem(2));

        return player;
    }
    private Store convertDataLineToStore(SinglyLinkedList splittedLine)
    {
        Store store = new Store();

        store.setId(Integer.parseInt((String)splittedLine.getItem(0)));
        store.setName((String)splittedLine.getItem(1));

        return store;
    }
    private Product convertDataLineToProduct(SinglyLinkedList splittedLine)
    {
        Product product = new Product();

        product.setId(Integer.parseInt((String)splittedLine.getItem(0)));
        product.setStoreId(Integer.parseInt((String)splittedLine.getItem(1)));
        product.setName((String)splittedLine.getItem(2));
        product.setPrice(Double.parseDouble((String)splittedLine.getItem(3))); 

        return product;
    }


    private String convertUserToDataLine(User user, String delimiter)
    {
        return user.getId() + delimiter + user.getUsername() + delimiter + user.getPassword();
    }
    private String convertPlayerToDataLine(Player player, String delimiter)
    {
        return player.getId() + delimiter + player.getUsername() + delimiter + player.getPassword();
    }
    private String convertStoreToDataLine(Store store, String delimiter)
    {
        return store.getId() + delimiter + store.getName();
    }
    private String convertProductToDataLine(Product product, String delimiter)
    {
        return product.getId() + delimiter + product.getStoreId() + delimiter + product.getName() + delimiter + product.getPrice();
    }


    private void loadAllUsersFromFile(String fileName)
    {
        String userDataLine;
        
        try
        {
            BufferedReader reader = new BufferedReader(new FileReader(fileName));

            userDataLine = reader.readLine();

            while (userDataLine != null)
            {
                if (!userDataLine.isEmpty())
                    allUsers.append(convertDataLineToUser(splitDataLine(userDataLine, "|")));

                userDataLine = reader.readLine();
            }

            reader.close();
        }
        catch (IOException e)
        {
            System.out.println("Error Reading : " + fileName);
        }
    }
    private void loadAllPlayersFromFile(String fileName)
    {
        String playerDataLine;

        try
        {
            BufferedReader reader = new BufferedReader(new FileReader(fileName));

            playerDataLine = reader.readLine();

            while (playerDataLine != null)
            {
                if (!playerDataLine.isEmpty())
                    allPlayers.append(convertDataLineToPlayer(splitDataLine(playerDataLine, "|")));

                playerDataLine = reader.readLine();
            }

            reader.close();
        }
        catch (IOException e)
        {
            System.out.println("Error Reading : " + fileName);
        }
    }
    private void loadAllStoresFromFile(String fileName)
    {
        String storeDataLine;

        try
        {
            BufferedReader reader = new BufferedReader(new FileReader(fileName));

            storeDataLine = reader.readLine();

            while (storeDataLine != null)
            {
                if (!storeDataLine.isEmpty())
                    allStores.append(convertDataLineToStore(splitDataLine(storeDataLine, "|")));

                storeDataLine = reader.readLine();
            }

            reader.close();
        }
        catch (IOException e)
        {
            System.out.println("Error Reading : " + fileName);
        }
    }
    private void loadAllProductsFromFile(String fileName)
    {
        String productDataLine;

        try
        {
            BufferedReader reader = new BufferedReader(new FileReader(fileName));

            productDataLine = reader.readLine();

            while (productDataLine != null)
            {
                if (!productDataLine.isEmpty())
                {
                    Product product = convertDataLineToProduct(splitDataLine(productDataLine, "|"));
                    Store store = findStoreById(product.getStoreId());

                    if (store != null)
                        store.addProduct(product);
                }

                productDataLine = reader.readLine();
            }

            reader.close();
        }
        catch (IOException e)
        {
            System.out.println("Error Reading : " + fileName);
        }
    }
    public void loadAllDataFromFiles()
    {
        loadAllUsersFromFile("UsersFile.txt");
        loadAllPlayersFromFile("PlayersFile.txt");
        loadAllStoresFromFile("StoresFile.txt"); 
        loadAllProductsFromFile("ProductsFile.txt"); 
    }


    public void saveAllUsersToFile(String fileName)
    {
        try
        {
            BufferedWriter writer = new BufferedWriter(new FileWriter(fileName));

            Node current = allUsers.head;

            while (current != null)
            {
                writer.write(convertUserToDataLine((User)current.data, "|"));
                writer.newLine();

                current = current.next;
            }

            writer.close();
        }
        catch (IOException e)
        {
            System.out.println("Error Writing.");
        }
    }
    public void saveAllPlayersToFile(String fileName)
    {
        try
        {
            BufferedWriter writer = new BufferedWriter(new FileWriter(fileName));

            Node current = allPlayers.head;

            while (current != null)
            {
                writer.write(convertPlayerToDataLine((Player)current.data, "|"));
                writer.newLine();

                current = current.next;
            }

            writer.close();
        }
        catch (IOException e)
        {
            System.out.println("Error Writing.");
        }
    }
    public void saveAllStoresToFile(String fileName)
    {
        try
        {
            BufferedWriter writer = new BufferedWriter(new FileWriter(fileName));

            Node current = allStores.head;

            while (current != null)
            {
                writer.write(convertStoreToDataLine((Store)current.data, "|"));
                writer.newLine();

                current = current.next;
            }

            writer.close();
        }
        catch (IOException e)
        {
            System.out.println("Error Writing.");
        }
    }
    public void saveAllProductsToFile(String fileName)
    {
        try
        {
            BufferedWriter writer = new BufferedWriter(new FileWriter(fileName));

            Node current = allStores.head;

            while (current != null)
            {
                Store store = (Store)current.data;

                Node pCurrent = store.getProducts().head;

                while (pCurrent != null)
                {
                    Product product = (Product)pCurrent.data;
                
                    writer.write(convertProductToDataLine(product, "|"));
                    writer.newLine();
                
                    pCurrent = pCurrent.next;
                }

                current = current.next;
            }

            writer.close();
        }
        catch (IOException e)
        {
            System.out.println("Error Writing.");
        }
    }


    public void showAllStoresAndProducts()
    {
        System.out.print("\033c");

        Node current = allStores.head;

        System.out.println("\n\t\t\t\t\t\t\t\t\t  All Stores And Products\n\n");

        while(current != null)
        {
            Store store = (Store)current.data;

            System.out.println("\t\t\t\t\t\t\t\t" + store.getName() + " (Store ID : " + store.getId() + ")   " + store.getProducts().getLength() + " Product(s)");
            System.out.println("--------------------------------------------------------------------------------------------------------------------------------------------------------------------------");

            if (store.getProducts().head == null)
                System.out.println("\n\t\t\t\t\t\t\t\t\tNo Products In This Store.");
            else
            {
                System.out.printf("| %-42s| %-40s| %-40s| %s\n", "Product Name", "Product ID", "Product Price", "Rating Points");
                System.out.println("--------------------------------------------------------------------------------------------------------------------------------------------------------------------------\n");

                Node pCurrent = store.getProducts().head;

                while (pCurrent != null)
                {
                    Product product = (Product)pCurrent.data;

                    System.out.printf("| %-42s| %-40s| %-40s| %s\n",
                    product.getName(),
                    product.getId(),
                    product.getPrice(),
                    product.getPoints());

                    pCurrent = pCurrent.next;
                }
            }

            System.out.println("\n--------------------------------------------------------------------------------------------------------------------------------------------------------------------------\n\n\n");

            current = current.next;
        }
    }


    public void removeStoreProducts(int storeId)
    {
        Node current = allPlayers.head;

        while(current != null)
        {
            Player player = (Player)current.data;

            Node dCurrent = player.getDecorationSet().head;

            while (dCurrent != null)
            {
                Product product = (Product)dCurrent.data;

                if(product.getStoreId() == storeId)
                {
                    player.getDecorationSet().remove(product);
                    player.setBudget(player.getBudget() + product.getCurrentPrice());

                }

                dCurrent = dCurrent.next;
            }

            current = current.next;
        }
    }
    public void removeProductFromPlayers(int storeId, int productId)
    {
        Node current = allPlayers.head;

        while(current != null)
        {
            Player player = (Player)current.data;

            Node dCurrent = player.getDecorationSet().head;

            while (dCurrent != null)
            {
                Product product = (Product)dCurrent.data;

                if(product.getStoreId() == storeId && product.getId() == productId)
                {
                    player.getDecorationSet().remove(product);
                    player.setBudget(player.getBudget() + product.getCurrentPrice());

                }

                dCurrent = dCurrent.next;
            }

            current = current.next;
        }
    }


    public boolean isUserIdExist(int id)
    {
        Node current = allUsers.head;

        while (current != null)
        {
            if (((User)current.data).getId() == id)
                return true;

            current = current.next;
        }

        return false;
    }
    public boolean isPlayerIdExist(int id)
    {
        Node current = allPlayers.head;

        while (current != null)
        {
            if (((Player)current.data).getId() == id)
                return true;

            current = current.next;
        }

        return false;
    }
    public User findUser(String username, String password)
    {   
        Node current = allUsers.head;

        while (current != null)
        {
            User user = (User)current.data;

            if (user.getUsername().equals(username) && user.getPassword().equals(password))
                return user;

            current = current.next;
        }

        return null;
    }
    public Player findPlayer(String username, String password)
    {
        Node current = allPlayers.head;

        while (current != null)
        {
            Player player = (Player)current.data;

            if (player.getUsername().equals(username) && player.getPassword().equals(password))
                return player;

            current = current.next;
        }

        return null;  
    }
    

    public Store findStoreById(int id)
    {
        Node current = allStores.head;

        while (current != null)
        {
            if (((Store)current.data).getId() == id)
                return (Store)current.data;

            current = current.next;
        }

        return null;
    }
    public Product findProductById()
    {
        System.out.print("\t\t\t\t\t\t\tEnter Store ID : ");
        int storeId = DataManagement.input.nextInt();

        System.out.print("\t\t\t\t\t\t\tEnter Product ID : ");
        int productId = DataManagement.input.nextInt();

        Store store = findStoreById(storeId);

        if (store == null)
            return null;

        return store.findProduct(productId);
    }
    public Product findProductById(int storeId, int productId)
    {
        Store store = findStoreById(storeId);

        if (store == null)
            return null;

        return store.findProduct(productId);
    }
}
class Login
{
    private Admin admin;
    private DataManagement data;

    public Login(DataManagement data, Admin admin)
    {
        this.data = data;
        this.admin = admin;
    }


    private String loginUsername;
    private String loginPassword;

    public void setLoginUsername(String loginUsername)
    {
        this.loginUsername = loginUsername;
    }
    public void setLoginPassword(String loginPassword)
    {
        this.loginPassword = loginPassword;
    }

    public String getLoginUsername()
    {
        return loginUsername;
    }
    public String getLoginPassword()
    {
        return loginPassword;
    }


    public void readUsernameAndPassword()
    {
        System.out.print("\t\t\t\t\t\t\tEnter Username : ");
        setLoginUsername(DataManagement.input.next());

        System.out.print("\t\t\t\t\t\t\tEnter Password : ");
        setLoginPassword(DataManagement.input.next());
    }
    public boolean loginRetry()
    {
        char answer;

        System.out.println("\t\t\t\t\t\t\t\033[31mInvalid Username Or Password, Would U Like To Try Again ? (Y/N)\033[0m");
        System.out.print("\t\t\t\t\t\t\tYour Answer : ");
        answer = DataManagement.input.next().charAt(0);

        return (answer == 'Y' || answer == 'y');
    }


    public boolean adminLogin()
    {
        System.out.print("\033c");

        System.out.println("\t\t\t\t\t\t\t------------------------------------------------------------");
        System.out.println("\t\t\t\t\t\t\t\t\t     Admin Login Screen");
        System.out.println("\t\t\t\t\t\t\t------------------------------------------------------------\n");

        System.out.println("\t\t\t\t\t\t\tPlease Login First.\n\n");

        boolean isValidAdmin;

        do
        {
            readUsernameAndPassword();
            isValidAdmin = getLoginUsername().equals(admin.getUsername()) && getLoginPassword().equals(admin.getPassword());

            if (isValidAdmin)
                return true;

        } while (loginRetry());

        return false;
    }
    public User userLogin()
    {
        System.out.print("\033c");

        System.out.println("\t\t\t\t\t\t\t------------------------------------------------------------");
        System.out.println("\t\t\t\t\t\t\t\t\t     User Login Screen");
        System.out.println("\t\t\t\t\t\t\t------------------------------------------------------------\n");

        System.out.println("\t\t\t\t\t\t\tPlease Login First.\n\n");

        User user;

        do
        {
            readUsernameAndPassword();
            user = data.findUser(getLoginUsername(), getLoginPassword());

            if (user != null)
                return user;

        }while (loginRetry());

        return null;
    }
    public Player playerLogin()
    {
        System.out.print("\033c");

        System.out.println("\t\t\t\t\t\t\t------------------------------------------------------------");
        System.out.println("\t\t\t\t\t\t\t\t\t    Player Login Screen");
        System.out.println("\t\t\t\t\t\t\t------------------------------------------------------------\n");

        System.out.println("\t\t\t\t\t\t\tPlease Login First.\n\n");

        Player player;

        do
        {
            readUsernameAndPassword();
            player = data.findPlayer(getLoginUsername(), getLoginPassword());

            if (player != null)
                return player;

        } while (loginRetry());

        return null;
    }
    
}
class MenuSystem
{
    private Login login;
    private Admin admin;
    private DataManagement data;
    private Competition competition;


    public MenuSystem(Login login, Admin admin, DataManagement data, Competition competition)
    {
        this.login = login;
        this.admin = admin;
        this.data = data;
        this.competition = competition;
    }


    enum enMainMenuOptions { eAdminMenu, eUserMenu, ePlayerMenu, eCompetitionResult, eExit }
    enum enAdminMenuOptions { eShowAllStoresAndProducts, eAddStore, eUpdateStore, eRemoveStore, eAddProduct, eUpdateProduct, eRemoveProduct, eAddNewUser, eAddNewPlayer, eStartAuction, eCloseAuction, eShowAllTransactionsHistory, eBackToPreviousMenu }
    enum enUserMenuOptions { eShowAllStoresAndProducts, eShowMyInfo, eAddPoints, eUpdatePoints, eRemovePoints, eBackToPreviousMenu }
    enum enPlayerMenuOptions { eShowAllStoresAndProducts, eShowMyInfo, eSearchProduct, eBuyProduct, eSellProduct, eReplaceProduct, eUndo, eRedo, eShowPlayerTransactionsHistory, eShowAuction, ePlaceBid, eBackToPreviousMenu }


    private void pressEnterToContinue()
    {
        System.out.print("\n\n\t\t\t\t\t\t\t\t\tPress Enter To Continue...");
        DataManagement.input.nextLine();
        DataManagement.input.nextLine();
    }
    private int readOption(int from, int to)
    {
        int option;

        do
        {
            System.out.print("\t\t\t\t\t\t\tChoose Option : ");
            option = DataManagement.input.nextInt();

            if (option < from || option > to)
                System.out.println("\t\t\t\t\t\t\tInvalid Choice Please Try Again.");
  
        } while (option < from || option > to);

        return option;
    }


    private void showMainMenu()
    {
        System.out.println("\t\t\t\t\t\t\t------------------------------------------------------------");
        System.out.println("\t\t\t\t\t\t\t\t\t\t  Main Menu");
        System.out.println("\t\t\t\t\t\t\t------------------------------------------------------------\n");

        System.out.println("\t\t\t\t\t\t\t[1] Admin Menu.");
        System.out.println("\t\t\t\t\t\t\t[2] User Menu.");
        System.out.println("\t\t\t\t\t\t\t[3] Player Menu.");
        System.out.println("\t\t\t\t\t\t\t[4] Competition Results.");
        System.out.println("\t\t\t\t\t\t\t[5] Exit.");

        System.out.println("\n\t\t\t\t\t\t\t------------------------------------------------------------\n");
    }
    private void showAdminMenu()
    {
        System.out.println("\t\t\t\t\t\t\t------------------------------------------------------------");
        System.out.println("\t\t\t\t\t\t\t\t\t\t Admin Menu");
        System.out.println("\t\t\t\t\t\t\t------------------------------------------------------------\n");

        System.out.println("\t\t\t\t\t\t\t[01] Show All Stores And Products.");
        System.out.println("\t\t\t\t\t\t\t[02] Add Store.");
        System.out.println("\t\t\t\t\t\t\t[03] Update Store.");
        System.out.println("\t\t\t\t\t\t\t[04] Remove Store.");
        System.out.println("\t\t\t\t\t\t\t[05] Add Product.");
        System.out.println("\t\t\t\t\t\t\t[06] Update Product.");
        System.out.println("\t\t\t\t\t\t\t[07] Remove Product.");
        System.out.println("\t\t\t\t\t\t\t[08] Add User.");
        System.out.println("\t\t\t\t\t\t\t[09] Add Player.");
        System.out.println("\t\t\t\t\t\t\t[10] Start Auction.");
        System.out.println("\t\t\t\t\t\t\t[11] Close Auction.");
        System.out.println("\t\t\t\t\t\t\t[12] Show All Transactions History.");
        System.out.println("\t\t\t\t\t\t\t[13] Back To Previous Menu.");

        System.out.println("\n\t\t\t\t\t\t\t------------------------------------------------------------\n");
    }
    private void showUserMenu()
    {
        System.out.println("\t\t\t\t\t\t\t------------------------------------------------------------");
        System.out.println("\t\t\t\t\t\t\t\t\t\t  User Menu");
        System.out.println("\t\t\t\t\t\t\t------------------------------------------------------------\n");

        System.out.println("\t\t\t\t\t\t\t[1] Show All Stores And Products.");
        System.out.println("\t\t\t\t\t\t\t[2] Show My Info.");
        System.out.println("\t\t\t\t\t\t\t[3] Add Points.");
        System.out.println("\t\t\t\t\t\t\t[4] Update Points.");
        System.out.println("\t\t\t\t\t\t\t[5] Remove Points.");
        System.out.println("\t\t\t\t\t\t\t[6] Back To Previous Menu.");

        System.out.println("\n\t\t\t\t\t\t\t------------------------------------------------------------\n");
    }
    private void showPlayerMenu()
    {
        System.out.println("\t\t\t\t\t\t\t------------------------------------------------------------");
        System.out.println("\t\t\t\t\t\t\t\t\t\tPlayer Menu");
        System.out.println("\t\t\t\t\t\t\t------------------------------------------------------------\n");

        System.out.println("\t\t\t\t\t\t\t[01] Show All Stores And Products.");
        System.out.println("\t\t\t\t\t\t\t[02] Show My Info.");
        System.out.println("\t\t\t\t\t\t\t[03] Search Product.");
        System.out.println("\t\t\t\t\t\t\t[04] Buy Product.");
        System.out.println("\t\t\t\t\t\t\t[05] Sell Product.");
        System.out.println("\t\t\t\t\t\t\t[06] Replace Product.");
        System.out.println("\t\t\t\t\t\t\t[07] Undo.");
        System.out.println("\t\t\t\t\t\t\t[08] Redo.");
        System.out.println("\t\t\t\t\t\t\t[09] Show Player Transactions History.");
        System.out.println("\t\t\t\t\t\t\t[10] Show Auction.");
        System.out.println("\t\t\t\t\t\t\t[11] Place Bid.");
        System.out.println("\t\t\t\t\t\t\t[12] Back To Previous Menu.");

        System.out.println("\n\t\t\t\t\t\t\t------------------------------------------------------------\n");
    }


    public void startMainMenu()
    {
        enMainMenuOptions option;

        do
        {
            showMainMenu();

            option = enMainMenuOptions.values()[readOption(1, 5) - 1];

            switch (option)
            {
                case eAdminMenu:
                {
                    startAdminMenu();
                    break;
                }
                case eUserMenu:
                {
                    startUserMenu();
                    break;
                }
                case ePlayerMenu:
                {
                    startPlayerMenu();
                    break;
                }
                case eCompetitionResult:
                {
                    System.out.print("\033c");
                    competition.showResults();
                    pressEnterToContinue();
                    System.out.print("\033c");
                    break;
                }
                case eExit:
                    break;
            }

        } while(option != enMainMenuOptions.eExit);
    }
    private void startAdminMenu()
    {
        if (!login.adminLogin())
        {
            System.out.print("\033c");
            return;
        }

        enAdminMenuOptions option;

        do
        {
            System.out.print("\033c");

            showAdminMenu();

            option = enAdminMenuOptions.values()[readOption(1, 13) - 1];

            switch (option)
            {
                case eShowAllStoresAndProducts:
                {
                    data.showAllStoresAndProducts();
                    pressEnterToContinue();
                    break;
                }
                case eAddStore:
                {
                    admin.addNewStore();
                    pressEnterToContinue();
                    break;
                }
                case eUpdateStore:
                {
                    admin.updateStore();
                    pressEnterToContinue();
                    break;
                }
                case eRemoveStore:
                {
                    admin.removeStore();
                    pressEnterToContinue();
                    break;
                }
                case eAddProduct:
                {
                    admin.addNewProduct();
                    pressEnterToContinue();
                    break;
                }
                case eUpdateProduct:
                {
                    admin.updateProduct();
                    pressEnterToContinue();
                    break;
                }
                case eRemoveProduct:
                {
                    admin.removeProduct();
                    pressEnterToContinue();
                    break;
                }
                case eAddNewUser:
                {
                    admin.addNewUser();
                    pressEnterToContinue();
                    break;
                }
                case eAddNewPlayer:
                {
                    admin.addNewPlayer();
                    pressEnterToContinue();
                    break;
                }
                case eStartAuction:
                {
                    admin.startAuction();
                    pressEnterToContinue();
                    break;
                }
                case eCloseAuction:
                {
                    admin.endAuction();
                    pressEnterToContinue();
                    break;
                }
                case eShowAllTransactionsHistory:
                {
                    TransactionsHistorty.showAllTransactionsHistory(data.transactionsHistory);
                    pressEnterToContinue();
                    break;
                }
                case eBackToPreviousMenu:
                {
                    System.out.print("\033c");
                    break;
                }
            }

        } while(option != enAdminMenuOptions.eBackToPreviousMenu);
    }
    private void startUserMenu()
    {
        User user = login.userLogin();

        if (user == null)
        {
            System.out.print("\033c");
            return;
        }

        user.setData(data);
        
        enUserMenuOptions option;

        do
        {
            System.out.print("\033c");

            showUserMenu();

            option = enUserMenuOptions.values()[readOption(1, 6) - 1];

            switch (option)
            {
                case eShowAllStoresAndProducts:
                {
                    data.showAllStoresAndProducts();
                    pressEnterToContinue();
                    break;
                }
                case eShowMyInfo:
                {
                    user.showInfo();
                    pressEnterToContinue();
                    break;
                }
                case eAddPoints:
                {
                    user.addPoints();
                    pressEnterToContinue();
                    break;
                }
                case eUpdatePoints:
                {
                    user.updatePoints();
                    pressEnterToContinue();
                    break;
                }
                case eRemovePoints:
                {
                    user.removePoints();
                    pressEnterToContinue();
                    break;
                }
                case eBackToPreviousMenu:
                {
                    System.out.print("\033c");
                    break;
                }
            }

        } while(option != enUserMenuOptions.eBackToPreviousMenu);
    }
    private void startPlayerMenu()
    {
        System.out.print("\033c");

        Player player = login.playerLogin();

        if (player == null)
        {
            System.out.print("\033c");
            return;
        }

        player.setData(data);

        enPlayerMenuOptions option;

        do
        {
            System.out.print("\033c");

            showPlayerMenu();

            option = enPlayerMenuOptions.values()[readOption(1, 12) - 1];

            switch (option)
            {
                case eShowAllStoresAndProducts:
                {   
                    data.showAllStoresAndProducts();
                    pressEnterToContinue();
                    break;
                }
                case eShowMyInfo:
                {
                    player.showInfo();
                    pressEnterToContinue();
                    break;
                }
                case eSearchProduct:
                {
                    player.searchProduct();
                    pressEnterToContinue();
                    break;
                }
                case eBuyProduct:
                {
                    player.buyProduct();
                    pressEnterToContinue();
                    break;
                }
                case eSellProduct:
                {
                    player.sellProduct();
                    pressEnterToContinue();
                    break;
                }
                case eReplaceProduct:
                {
                    player.replaceProduct();
                    pressEnterToContinue();
                    break;
                }
                case eUndo:
                {
                    player.undo();
                    pressEnterToContinue();
                    break;
                }
                case eRedo:
                {
                    player.redo();
                    pressEnterToContinue();
                    break;
                }
                case eShowPlayerTransactionsHistory:
                {
                    TransactionsHistorty.showPlayerTransactionsHistory(data.transactionsHistory, player.getId());
                    pressEnterToContinue();
                    break;
                }
                case eShowAuction:
                {
                    player.showAuction();
                    pressEnterToContinue();
                    break;
                }
                case ePlaceBid:
                {
                    player.placeBid();
                    pressEnterToContinue();
                    break;
                }
                case eBackToPreviousMenu:
                {
                    System.out.print("\033c");
                    break;
                }
            }

        } while(option != enPlayerMenuOptions.eBackToPreviousMenu);
    }
}

class Admin
{
    private final String USERNAME = "Admin";
    private final String PASSWORD = "00000";

    private DataManagement data;

    public Admin(DataManagement data)
    {
        this.data = data;
    }

    public String getUsername()
    {
        return USERNAME;
    }
    public String getPassword()
    {
        return PASSWORD;
    }


    private int readNewUserId()
    {
        int id;
        boolean repeatedId;

        do
        {
            System.out.print("\t\t\t\t\t\t\tEnter ID : ");
            id = DataManagement.input.nextInt();

            repeatedId = data.isUserIdExist(id);

            if (repeatedId)
                System.out.println("\t\t\t\t\t\t\tThis ID Already Exists, Please Try Again.");

        }while (repeatedId);

        return id;
    }
    private User readNewUser()
    {
        User user = new User();

        user.setId(readNewUserId());

        System.out.print("\t\t\t\t\t\t\tEnter Username : ");
        user.setUsername(DataManagement.input.next());

        System.out.print("\t\t\t\t\t\t\tEnter Password : ");
        user.setPassword(DataManagement.input.next());

        return user;
    }
    public void addNewUser()
    {
        System.out.print("\033c");

        System.out.println("\t\t\t\t\t\t\t------------------------------------------------------------");
        System.out.println("\t\t\t\t\t\t\t\t\t\tAdd New User");
        System.out.println("\t\t\t\t\t\t\t------------------------------------------------------------\n");

        User user = readNewUser();

        data.allUsers.append(user);
        data.saveAllUsersToFile("UsersFile.txt");

        System.out.println("\t\t\t\t\t\t\tUser Added.");
    }


    private int readNewPlayerId()
    {
        int id;
        boolean repeatedId;

        do
        {
            System.out.print("\t\t\t\t\t\t\tEnter Player ID : ");
            id = DataManagement.input.nextInt();

            repeatedId = data.isPlayerIdExist(id);

            if (repeatedId)
                System.out.println("\t\t\t\t\t\t\tThis ID Already Exists, Please Try Again.");

        } while (repeatedId);

        return id;
    }
    private Player readNewPlayer()
    {
        Player player = new Player();

        player.setId(readNewPlayerId());

        System.out.print("\t\t\t\t\t\t\tEnter Player Name : ");
        player.setUsername(DataManagement.input.next());

        System.out.print("\t\t\t\t\t\t\tEnter Password : ");
        player.setPassword(DataManagement.input.next());

        return player;
    }
    public void addNewPlayer()
    {
        System.out.print("\033c");

        System.out.println("\t\t\t\t\t\t\t------------------------------------------------------------");
        System.out.println("\t\t\t\t\t\t\t\t\t       Add New Player");
        System.out.println("\t\t\t\t\t\t\t------------------------------------------------------------\n");

        Player player = readNewPlayer();

        data.allPlayers.append(player);
        data.saveAllPlayersToFile("PlayersFile.txt");

        System.out.println("\t\t\t\t\t\t\tPlayer Added.");
    }


    private int readNewStoreId()
    {
        int id;
        boolean repeatedId;

        do
        {
            System.out.print("\t\t\t\t\t\t\tEnter Store ID : ");
            id = DataManagement.input.nextInt();

            repeatedId = (data.findStoreById(id) != null);

            if (repeatedId)
                System.out.println("\t\t\t\t\t\t\tThis ID Already Exists, Please Try Again.");

        } while (repeatedId);

        return id;
    }
    private Store readNewStore()
    {
        Store store = new Store();

        store.setId(readNewStoreId());

        System.out.print("\t\t\t\t\t\t\tEnter Store Name : ");
        store.setName(DataManagement.input.next());

        return store;
    }
    public void addNewStore()
    {
        System.out.print("\033c");

        System.out.println("\t\t\t\t\t\t\t------------------------------------------------------------");
        System.out.println("\t\t\t\t\t\t\t\t\t\tAdd New Store");
        System.out.println("\t\t\t\t\t\t\t------------------------------------------------------------\n");

        Store store = readNewStore();

        data.allStores.append(store);
        data.saveAllStoresToFile("StoresFile.txt");

        System.out.println("\t\t\t\t\t\t\tStore Added.");
    }
    public void removeStore()
    {
        System.out.print("\033c");

        System.out.println("\t\t\t\t\t\t\t------------------------------------------------------------");
        System.out.println("\t\t\t\t\t\t\t\t\t\tRemove Store");
        System.out.println("\t\t\t\t\t\t\t------------------------------------------------------------\n");

        System.out.print("\t\t\t\t\t\t\tEnter Store ID : ");
        Store store = data.findStoreById(DataManagement.input.nextInt());

        if (store == null)
        {
            System.out.println("\t\t\t\t\t\t\tStore Not Found.");
            return;
        }

        if (data.currentAuction != null && data.currentAuction.getProduct().getStoreId() == store.getId())
        {
            System.out.println("\t\t\t\t\t\t\tCan't Remove While In A Running Auction, Close The Auction First.");
            return;
        }

        data.removeStoreProducts(store.getId());
        data.allStores.remove(store);
        data.saveAllStoresToFile("StoresFile.txt");
        data.saveAllProductsToFile("ProductsFile.txt");

        System.out.println("\t\t\t\t\t\t\tStore Removed.");
    }
    public void updateStore()
    {
        System.out.print("\033c");

        System.out.println("\t\t\t\t\t\t\t------------------------------------------------------------");
        System.out.println("\t\t\t\t\t\t\t\t\t\tUpdate Store");
        System.out.println("\t\t\t\t\t\t\t------------------------------------------------------------\n");

        System.out.print("\t\t\t\t\t\t\tEnter Store ID : ");
        Store store = data.findStoreById(DataManagement.input.nextInt());

        if (store == null)
        {
            System.out.println("\t\t\t\t\t\t\tStore Not Found.");
            return;
        }

        System.out.print("\t\t\t\t\t\t\tEnter New Store Name : ");
        store.setName(DataManagement.input.next());

        data.saveAllStoresToFile("StoresFile.txt");

        System.out.println("\t\t\t\t\t\t\tStore Updated.");
    }


    private int readExistingStoreId()
    {
        int storeId;
        boolean notFound;

        do
        {
            System.out.print("\t\t\t\t\t\t\tEnter Store ID : ");
            storeId = DataManagement.input.nextInt();

            notFound = (data.findStoreById(storeId) == null);

            if (notFound)
                System.out.println("\t\t\t\t\t\t\tStore Not Found, Please Try Again.");

        }while (notFound);

        return storeId;
    }
    private int readNewProductId(int storeId)
    {
        int productId;
        boolean repeatedId;

        do
        {
            System.out.print("\t\t\t\t\t\t\tEnter Product ID : ");
            productId = DataManagement.input.nextInt();

            repeatedId = (data.findProductById(storeId, productId) != null);

            if (repeatedId)
                System.out.println("\t\t\t\t\t\t\tThis Product ID Already Exists In This Store, Please Enter A New One.");

        }while(repeatedId);

        return productId;
    }
    private Product readNewProduct()
    {
        Product product = new Product();

        product.setStoreId(readExistingStoreId());
        
        product.setId(readNewProductId(product.getStoreId()));

        System.out.print("\t\t\t\t\t\t\tEnter Product Name : ");
        product.setName(DataManagement.input.next());

        System.out.print("\t\t\t\t\t\t\tEnter Product Price : ");
        product.setPrice(DataManagement.input.nextDouble());

        return product;
    }
    public void addNewProduct()
    {
        System.out.print("\033c");

        System.out.println("\t\t\t\t\t\t\t------------------------------------------------------------");
        System.out.println("\t\t\t\t\t\t\t\t\t      Add New Product");
        System.out.println("\t\t\t\t\t\t\t------------------------------------------------------------\n");

        if (data.allStores.head == null)
        {
            System.out.println("\t\t\t\t\t\t\tNo Stores Available, Add A Store First.");
            return;
        }

        Product product = readNewProduct();

        data.findStoreById(product.getStoreId()).addProduct(product);
        data.saveAllProductsToFile("ProductsFile.txt");

        System.out.println("\t\t\t\t\t\t\tProduct Added.");
    }
    public void removeProduct()
    {
        System.out.print("\033c");

        System.out.println("\t\t\t\t\t\t\t------------------------------------------------------------");
        System.out.println("\t\t\t\t\t\t\t\t\t       Remove Product");
        System.out.println("\t\t\t\t\t\t\t------------------------------------------------------------\n");


        Product product = data.findProductById();

        if (product == null)
        {
            System.out.println("\t\t\t\t\t\t\tProduct Not Found.");
            return;
        }

        if(data.currentAuction != null)
        {
            Product auctionProduct = data.currentAuction.getProduct();

            if(auctionProduct.getStoreId() == product.getStoreId() && auctionProduct.getId() == product.getId())
            {
                System.out.println("\t\t\t\t\t\t\tCan't Remove While In A Running Auction, Close The Auction First.");
                return;
            }
        }

        data.removeProductFromPlayers(product.getStoreId(), product.getId());
        data.findStoreById(product.getStoreId()).removeProduct(product.getId());
        data.saveAllProductsToFile("ProductsFile.txt");
        
        System.out.println("\t\t\t\t\t\t\tProduct Removed.");
    }
    public void updateProduct()
    {
        System.out.print("\033c");

        System.out.println("\t\t\t\t\t\t\t------------------------------------------------------------");
        System.out.println("\t\t\t\t\t\t\t\t\t       Update Product");
        System.out.println("\t\t\t\t\t\t\t------------------------------------------------------------\n");

        Product product = data.findProductById();

        if (product == null)
        {
            System.out.println("\t\t\t\t\t\t\tProduct Not Found.");
            return;
        }

        System.out.print("\t\t\t\t\t\t\tEnter New Product Name : ");
        String newName = DataManagement.input.next();

        System.out.print("\t\t\t\t\t\t\tEnter New Product Price : ");
        double newPrice = DataManagement.input.nextDouble();

        data.findStoreById(product.getStoreId()).updateProduct(product.getId(), newName, newPrice);
        data.saveAllProductsToFile("ProductsFile.txt");
        
        System.out.println("\t\t\t\t\t\t\tProduct Updated.");
    }

    public void startAuction()
    {
        System.out.print("\033c");
    
        System.out.println("\t\t\t\t\t\t\t------------------------------------------------------------");
        System.out.println("\t\t\t\t\t\t\t\t\t\tStart Auction");
        System.out.println("\t\t\t\t\t\t\t------------------------------------------------------------\n");
    
        if (data.currentAuction != null)
        {
            System.out.println("\t\t\t\t\t\t\tAn Auction Is Already Running.");
            return;
        }
    
        Product product = data.findProductById();
    
        if (product == null)
        {
            System.out.println("\t\t\t\t\t\t\tProduct Not Found.");
            return;
        }
    
        System.out.print("\t\t\t\t\t\t\tEnter Start Price (Current Price = 0) : ");
        double startPrice = DataManagement.input.nextDouble();
    
        data.currentAuction = new Auction(product, startPrice);
    
        System.out.println("\t\t\t\t\t\t\tAuction Started.");
    }
    public void endAuction()
    {
        System.out.print("\033c");
    
        System.out.println("\t\t\t\t\t\t\t------------------------------------------------------------");
        System.out.println("\t\t\t\t\t\t\t\t\t\tClose Auction");
        System.out.println("\t\t\t\t\t\t\t------------------------------------------------------------\n");
    
        if (data.currentAuction == null)
        {
            System.out.println("\t\t\t\t\t\t\tNo Auction Is Running.");
            return;
        }

        String result = data.currentAuction.closeAuction();

        if (result.equals("Winner Can't Pay Anymore."))
        {
            System.out.println("\n\t\t\t\t\t\t\t\t   \033[31mProduct Not Bought, Winner Can't Pay.\033[0m");
        }
        else if (result.startsWith("Winner"))
        {
            System.out.println("\t\t\t\t\t\t\t" + result);
            System.out.println("\n\t\t\t\t\t\t\t\t\t\033[32mProduct Bought Successfully.\033[0m");
        }
        else
            System.out.println("\t\t\t\t\t\t\t" + result);
    
        data.currentAuction = null;
    }
}
class User
{
    private int id;
    private String username;
    private String password;
    private DataManagement data;


    public void setId(int id)
    {
        this.id = id;
    }
    public void setUsername(String username)
    {
        this.username = username;
    }
    public void setPassword(String password)
    {
        this.password = password;
    }
    public void setData(DataManagement data)
    {
        this.data = data;
    }


    public int getId()
    {
        return id;
    }
    public String getUsername()
    {
        return username;
    }
    public String getPassword()
    {
        return password;
    }


    public void showInfo()
    {
        System.out.print("\033c");

        System.out.println("\t\t\t\t\t\t\t------------------------------------------------------------");
        System.out.println("\t\t\t\t\t\t\t\t\t\tShow My Info");
        System.out.println("\t\t\t\t\t\t\t------------------------------------------------------------\n");

        System.out.println("\t\t\t\t\t\t\tID        : " + id);
        System.out.println("\t\t\t\t\t\t\tUsername  : " + username);
        System.out.println("\t\t\t\t\t\t\tPassword  : " + password);
    }
    public void addPoints()
    {
        System.out.print("\033c");

        System.out.println("\t\t\t\t\t\t\t------------------------------------------------------------");
        System.out.println("\t\t\t\t\t\t\t\t\t\t Add Points");
        System.out.println("\t\t\t\t\t\t\t------------------------------------------------------------\n");

        Product product = data.findProductById();

        if (product == null)
        {
            System.out.println("\t\t\t\t\t\t\tProduct Not Found.");
            return;
        }

        System.out.print("\t\t\t\t\t\t\tEnter Points To Add : ");
        product.setPoints(product.getPoints() + DataManagement.input.nextDouble());

        System.out.println("\t\t\t\t\t\t\tPoints Added. Total Points : " + product.getPoints());
    }
    public void updatePoints()
    {
        System.out.print("\033c");

        System.out.println("\t\t\t\t\t\t\t------------------------------------------------------------");
        System.out.println("\t\t\t\t\t\t\t\t\t\tUpdate Points");
        System.out.println("\t\t\t\t\t\t\t------------------------------------------------------------\n");

        Product product = data.findProductById();

        if (product == null)
        {
            System.out.println("\t\t\t\t\t\t\tProduct Not Found.");
            return;
        }

        System.out.print("\t\t\t\t\t\t\tEnter New Points : ");
        product.setPoints(DataManagement.input.nextDouble());

        System.out.println("\t\t\t\t\t\t\tPoints Updated. Total Points : " + product.getPoints());
    }
    public void removePoints()
    {
        System.out.print("\033c");

        System.out.println("\t\t\t\t\t\t\t------------------------------------------------------------");
        System.out.println("\t\t\t\t\t\t\t\t\t\tRemove Points");
        System.out.println("\t\t\t\t\t\t\t------------------------------------------------------------\n");

        Product product = data.findProductById();

        if (product == null)
        {
            System.out.println("\t\t\t\t\t\t\tProduct Not Found.");
            return;
        }

        System.out.print("\t\t\t\t\t\t\tEnter Points To Remove : ");
        double newPoints = product.getPoints() - DataManagement.input.nextDouble();

        product.setPoints(Math.max(newPoints, 0));

        System.out.println("\t\t\t\t\t\t\tPoints Removed. Total Points : " + product.getPoints());
    }

}
class Player
{
    private int id;
    private String username;
    private String password;
    private double budget;
    private DataManagement data;
    private SinglyLinkedList decorationSet;
    private Stack stack;


    public Player()
    {
        this.id = 0;
        this.username = null;
        this.password = null;
        this.budget = 100000;
        this.decorationSet = new SinglyLinkedList();
    }
    public Player(int id, String username, String password)
    {
        this.id = id;
        this.username = username;
        this.password = password;
        this.budget = 100000;
        this.decorationSet = new SinglyLinkedList();
    }


    public void setId(int id)
    {
        this.id = id;
    }
    public void setUsername(String username)
    {
        this.username = username;
    }
    public void setPassword(String password)
    {
        this.password = password;
    }
    public void setBudget(double budget)
    {
        this.budget = budget;
    }
    public void setData(DataManagement data)
    {
        this.data = data;
        if (stack == null)
            stack = new Stack(data); 
    }


    public int getId()
    {
        return id;
    }
    public String getUsername()
    {
        return username;
    }
    public String getPassword()
    {
        return password;
    }
    public double getBudget()
    {
        return budget;
    }
    public SinglyLinkedList getDecorationSet()
    {
        return decorationSet;
    }


    public void showInfo()
    {
        System.out.print("\033c");

        System.out.println("\t\t\t\t\t\t\t------------------------------------------------------------");
        System.out.println("\t\t\t\t\t\t\t\t\t\tShow My Info");
        System.out.println("\t\t\t\t\t\t\t------------------------------------------------------------\n");

        System.out.println("\t\t\t\t\t\t\tID               : " + id);
        System.out.println("\t\t\t\t\t\t\tName             : " + username);
        System.out.println("\t\t\t\t\t\t\tPassword         : " + password);
        System.out.println("\t\t\t\t\t\t\tBudget           : " + budget);
        System.out.println("\t\t\t\t\t\t\tTotal Points     : " + getTotalPoints());
        System.out.println("\t\t\t\t\t\t\tDecoration Set");
        displayDecorationSet();
    }
    public void searchProduct()
    {
        System.out.print("\033c");

        System.out.println("\t\t\t\t\t\t\t------------------------------------------------------------");
        System.out.println("\t\t\t\t\t\t\t\t\t       Search Product");
        System.out.println("\t\t\t\t\t\t\t------------------------------------------------------------\n");

        System.out.print("\t\t\t\t\t\t\tEnter Store ID : ");
        Store store = data.findStoreById(DataManagement.input.nextInt());

        if (store == null)
        {
            System.out.println("\n\t\t\t\t\t\t\t\t\t      \033[31mStore Not Found.\033[0m");
            return;
        }
            
        System.out.print("\t\t\t\t\t\t\tEnter Product Name : ");
        String name = DataManagement.input.next();

        Node current = store.getProducts().head;

        while (current != null)
        {
            Product product = (Product) current.data;

            if (product != null && product.getName() != null && product.getName().equalsIgnoreCase(name))
            {
                System.out.println("\t\t\t\t\t\t\tName      : " + product.getName());
                System.out.println("\t\t\t\t\t\t\tStore ID  : " + product.getStoreId());
                System.out.println("\t\t\t\t\t\t\tPoints    : " + product.getPoints());
                System.out.println("\t\t\t\t\t\t\tPrice     : " + product.getPrice());
                
                return;
            }

            current = current.next;
        }

        System.out.println("\n\t\t\t\t\t\t\t\t\t      \033[31mProduct Not Found.\033[0m");
    }
    public void buyProduct()
    {
        System.out.print("\033c");

        System.out.println("\t\t\t\t\t\t\t------------------------------------------------------------");
        System.out.println("\t\t\t\t\t\t\t\t\t\tBuy Product");
        System.out.println("\t\t\t\t\t\t\t------------------------------------------------------------\n");

        Product product = data.findProductById();

        if (product == null)
        {
            System.out.println("\n\t\t\t\t\t\t\t\t\t      \033[31mProduct Not Found.\033[0m");
            return;
        }

        if (product.getCurrentPrice() > budget)
        {
            System.out.println("\n\t\t\t\t\t\t\t\t\t     \033[31mNot Enough Budget.\033[0m");
            return;
        }

        decorationSet.append(product);
        budget -= product.getCurrentPrice();

        System.out.println("\n\t\t\t\t\t\t\t\t\t\033[32mProduct Bought Successfully.\033[0m");

        Store store = data.findStoreById(product.getStoreId());
        TransactionsHistorty.recordTransaction(data, this , store, product, "Buy");
        stack.saveLastTransaction((TransactionsHistorty)data.transactionsHistory.tail.data);
    }
    public void buyProduct(Product product)
    {
        decorationSet.append(product);
        budget -= product.getCurrentPrice();

        Store store = data.findStoreById(product.getStoreId());
        TransactionsHistorty.recordTransaction(data, this , store, product, "Buy");
        stack.saveLastTransaction((TransactionsHistorty)data.transactionsHistory.tail.data);
    }
    public void sellProduct()
    {
        System.out.print("\033c");

        System.out.println("\t\t\t\t\t\t\t------------------------------------------------------------");
        System.out.println("\t\t\t\t\t\t\t\t\t\tSell Product");
        System.out.println("\t\t\t\t\t\t\t------------------------------------------------------------\n");

        System.out.print("\t\t\t\t\t\t\tEnter Product Position : ");
        int position = DataManagement.input.nextInt();

        if (position < 1)
        {
            System.out.println("\n\t\t\t\t\t\t\t\t\t\033[31mInvalid Product Position.\033[0m");
            return;
        }

        Node current = decorationSet.head;

        for (int i = 1; current != null && i < position; i++)
            current = current.next;

        if (current == null)
        {
            System.out.println("\n\t\t\t\t\t\t\t\t\t\033[31mInvalid Product Position.\033[0m");
            return;
        }

        Product product = (Product)current.data;

        decorationSet.remove(product);
        budget += product.getCurrentPrice();

        System.out.println("\n\t\t\t\t\t\t\t\t\t\033[32mProduct Sold Successfully.\033[0m");

        Store store = data.findStoreById(product.getStoreId());
        TransactionsHistorty.recordTransaction(data, this , store, product, "Sell");
        stack.saveLastTransaction((TransactionsHistorty)data.transactionsHistory.tail.data);
    }
    public void replaceProduct()
    {
        System.out.print("\033c");

        System.out.println("\t\t\t\t\t\t\t------------------------------------------------------------");
        System.out.println("\t\t\t\t\t\t\t\t\t      Replace Product");
        System.out.println("\t\t\t\t\t\t\t------------------------------------------------------------\n");

        Product newProduct = data.findProductById();

        if (newProduct == null)
        {
            System.out.println("\n\t\t\t\t\t\t\t\t\t      \033[31mProduct Not Found.\033[0m");
            return;
        }
        
        System.out.print("\t\t\t\t\t\t\tEnter Product Position : ");
        int position = DataManagement.input.nextInt();

        Node current = decorationSet.head;

        for (int i = 1; current != null && i < position; i++)
            current = current.next;

        if (position < 1 || current == null)
        {
            System.out.println("\n\t\t\t\t\t\t\t\t\t\033[31mInvalid Product Position.\033[0m");
            return;
        }

        Product oldProduct = (Product)current.data;

        if (budget + oldProduct.getCurrentPrice() < newProduct.getCurrentPrice())
        {
            System.out.println("\n\t\t\t\t\t\t\t\t\t     \033[31mNot Enough Budget.\033[0m");
            return;
        }

        decorationSet.remove(oldProduct);
        decorationSet.append(newProduct);
        budget = budget + oldProduct.getCurrentPrice() - newProduct.getCurrentPrice();

        System.out.println("\n\t\t\t\t\t\t\t\t\t\033[32mProduct Replaced Successfully.\033[0m");

        Store store = data.findStoreById(newProduct.getStoreId());
        TransactionsHistorty.recordTransaction(data, this , store, newProduct, "Replace");
        stack.saveLastTransaction((TransactionsHistorty)data.transactionsHistory.tail.data);
        
        return;
    }
    public double getTotalPoints()
    {
        double total = 0;
        Node current = decorationSet.head;

        while (current != null)
        {
            total += ((Product)current.data).getPoints();
            current = current.next;
        }

        return total;
    }
    public void displayDecorationSet()
    {
        Node current = decorationSet.head;

        if (current == null)
            System.out.println("\t\t\t\t\t\t\tDecoration Set Is Empty.");

        while (current != null)
        {
            Product product = (Product)current.data;
            System.out.println("\t\t\t\t\t\t\t" + product.getName() + " | Price : " + product.getPrice() + " | Points : " + product.getPoints());
            current = current.next;
        }
    }
    public void showAuction()
    {
        System.out.print("\033c");

        System.out.println("\t\t\t\t\t\t\t------------------------------------------------------------");
        System.out.println("\t\t\t\t\t\t\t\t\t\tShow Auction");
        System.out.println("\t\t\t\t\t\t\t------------------------------------------------------------\n");

        if (data.currentAuction == null)
        {
            System.out.println("\t\t\t\t\t\t\tNo Auction Is Running.");
            return;
        }

        System.out.println("\t\t\t\t\t\t\tProduct     : " + data.currentAuction.getProduct().getName());
        System.out.println("\t\t\t\t\t\t\tHighest Bid : " + data.currentAuction.getHighestBid());
        System.out.println("\n\t\t\t\t\t\t\tBids :");
        data.currentAuction.placeBids();
    }
    public void placeBid()
    {
        System.out.print("\033c");

        System.out.println("\t\t\t\t\t\t\t------------------------------------------------------------");
        System.out.println("\t\t\t\t\t\t\t\t\t\tPlace Bid");
        System.out.println("\t\t\t\t\t\t\t------------------------------------------------------------\n");

        if (data.currentAuction == null)
        {
            System.out.println("\t\t\t\t\t\t\tNo Auction Is Running.");
            return;
        }

        System.out.print("\t\t\t\t\t\t\tEnter Your Bid : ");
        double amount = DataManagement.input.nextDouble();

        if (data.currentAuction.placeBid(this, amount))
            System.out.println("\t\t\t\t\t\t\tBid Placed.");
        else
            System.out.println("\t\t\t\t\t\t\tBid Rejected, It Must Be Higher Than The Highest Bid And Within Your Budget.");
    }

    public void undo()
    {
        System.out.print("\033c");

        System.out.println("\t\t\t\t\t\t\t------------------------------------------------------------");
        System.out.println("\t\t\t\t\t\t\t\t\t      Undo Transaction");
        System.out.println("\t\t\t\t\t\t\t------------------------------------------------------------\n");

        TransactionsHistorty transaction = stack.getLastTransaction();

        if (transaction == null || stack.getIsRemovedFromHistory())
        {
            System.out.println("\t\t\t\t\t\t\tNo Transaction To Undo.");
            return;
        }

        String type  = transaction.getTransactionType();
        int storeId  = transaction.getStoreId();
        int productId = transaction.getProductId();
        double price = transaction.getProductPrice();
        Product product = data.findProductById(storeId, productId);

        if (product == null || type.equals("Replace") || (type.equals("Sell") && price > budget))
        {
            System.out.println("\t\t\t\t\t\t\tCan't Undo This Transaction.");
            return;
        }

        stack.pop();

        if (type.equals("Buy"))
        {
            decorationSet.remove(product);
            budget += price;
        }
        else
        {
            decorationSet.append(product);
            budget -= price;
        }

        System.out.println("\t\t\t\t\t\t\tUndo Done.");
    }
    public void redo()
    {
        System.out.print("\033c");

        System.out.println("\t\t\t\t\t\t\t------------------------------------------------------------");
        System.out.println("\t\t\t\t\t\t\t\t\t      Redo Transaction");
        System.out.println("\t\t\t\t\t\t\t------------------------------------------------------------\n");
        
        TransactionsHistorty transaction = stack.getLastTransaction();

        if (transaction == null || !stack.getIsRemovedFromHistory())
        {
            System.out.println("\t\t\t\t\t\t\tNothing To Redo.");
            return;
        }

        String type = transaction.getTransactionType();
        double price = transaction.getProductPrice();
        Product product = data.findProductById(transaction.getStoreId(), transaction.getProductId());

        if (product == null || (type.equals("Buy") && price > budget))
        {
            System.out.println("\t\t\t\t\t\t\tCan't Redo Transaction.");
            return;
        }

        stack.push();

        if (type.equals("Buy"))
        {
            decorationSet.append(product);
            budget -= price;
        }
        else
        {
            decorationSet.remove(product);
            budget += price;
        }

        System.out.println("\t\t\t\t\t\t\tRedo Done.");
        
    }
}
class Store
{
    private int id;
    private String name;
    private SinglyLinkedList products;

    public Store()
    {
        this.products = new SinglyLinkedList();
    }
    public Store(int id, String name)
    {
        this.id = id;
        this.name = name;
        this.products = new SinglyLinkedList();
    }

    public void setId(int id)
    {
        this.id = id;
    }
    public void setName(String name)
    {
        this.name = name;
    }


    public int getId()
    {
        return id;
    }
    public String getName()
    {
        return name;
    }
    public SinglyLinkedList getProducts()
    {
        return products;
    }


    public void addProduct(Product product)
    {
        if (product!=null)
            products.append(product);
    }
    public void updateProduct(int productId, String newName, double newPrice)
    {
        Product product = findProduct(productId);
        if (product == null) 
            return;

        product.setName(newName);
        product.setPrice(newPrice);

        return;
    }
    public void removeProduct(int productId)
    {
        if (products == null || products.head == null)
            return;

        if (products.head.data instanceof Product)
        {
            Product headProduct = (Product) products.head.data;

            if (headProduct.getId() == productId)
            {
                products.head = products.head.next;
                if (products.head == null)
                    products.tail = null;

                return;
            }
        }

        Node prev = products.head;
        Node curr = products.head.next;

        while (curr != null)
        {
            if (curr.data instanceof Product)
            {
                Product p = (Product) curr.data;

                if (p.getId() == productId)
                {
                    prev.next = curr.next;

                    if (curr == products.tail)
                    {
                        products.tail = prev;
                    }

                    return;
                }
            }
            
            prev = curr;
            curr = curr.next;
        }

        return;
}
    public Product findProduct(int productId)
    {
        Node curr = products.head;
        while (curr != null)
        {
            if (curr.data instanceof Product)
            {
                Product p = (Product) curr.data;
                if (p.getId() == productId)
                    return p;
            }

            curr = curr.next;
        }
            
        return null;
    }
    public void displayProducts()
    {
        if (products.head == null)
        {
            System.out.println("No products in store.");
            return;
        }

        Node curr = products.head;

        while (curr != null)
        {
            System.out.println(curr.data);
            curr = curr.next;
        }
    }

    @Override 
    public String toString()
    {
        int count = 0;
        Node curr = products.head;

        while (curr != null)
        {
            count++;
            curr = curr.next;
        }

        return "Store{id=" + id + ", name='" + name + "', productsCount=" + count + "}";
    }
}
class Product
{
    private int storeId;
    private int id;
    private String name;
    private double price;
    private double currentPrice;
    private double points;
    private double lastPricedPoints;

    public Product()
    {

    }
    public Product(int id, String name, double price, int storeId )
    {
        this.id = id;
        this.name = name;
        this.price = price;
        this.currentPrice = price;
        this.points = 0;
        this.storeId = storeId;
    }


    public int getStoreId()
    {
        return storeId;
    }
    public int getId()
    {
        return id;
    }
    public String getName()
    {
        return name;
    }
    public double getPrice()
    {
        return price;
    }
    public double getCurrentPrice()
    {
        return currentPrice;
    }
    public double getPoints()
    {
        return points;
    }


    public void setStoreId(int storeId)
    {
        this.storeId = storeId;
    }
    public void setId(int id)
    {
        this.id = id;
    }
    public void setName(String name)
    {
        this.name = name;
    }
    public void setPrice(double price)
    {
        if (price>=0)
        {
            this.price = price;
            this.currentPrice  = price;
        }
    }
    public void setCurrentPrice(double currentPrice)
    {
        if (currentPrice>=0)
        {
            this.currentPrice = currentPrice;
        }   
    }
    public void setPoints(double points)
    {
        this.points = points;
        updatePriceByPoints();
    }

    public void updatePriceByPoints()
    {
        double change = this.points - this.lastPricedPoints;

        this.currentPrice = Math.max(this.currentPrice * (1.0 + change * 0.005), this.price * 0.5);
        this.lastPricedPoints = this.points;
    }

    @Override 
    public String toString()
    {
        return "Product {" +
        "id = " + id +
        ", name ='" + name + "'" +
        ", price =" + price +
        ", currentPrice =" + currentPrice +
        ", points =" + points +
        ", storeId =" + storeId +
        "}";
    }

}
class Competition
{
    private DataManagement data;
    private SinglyLinkedList rankedPlayers;
    private int firstPlacePrize;

    Competition(DataManagement data)
    {
        this.data = data;
        this.rankedPlayers = new SinglyLinkedList();
        this.firstPlacePrize = 0;
    }

    void buildRanking()
    {
        rankedPlayers = new SinglyLinkedList();
        Node current = data.allPlayers.head;

        while (current != null)
        {
            rankedPlayers.append(current.data);
            current = current.next;
        }
    }
    void sortPlayers()
    {
        Node i = rankedPlayers.head;

        while (i != null)
        {
            Node max = i;
            Node j = i.next;

            while (j != null)
            {
                if (((Player) j.data).getTotalPoints() > ((Player) max.data).getTotalPoints())
                    max = j;

                j = j.next;
            }

            Object temp = i.data;
            i.data = max.data;
            max.data = temp;

            i = i.next;
        }
    }
    void displayTop3()
    {
        System.out.println("\t\t\t\t\t\t\t------------------------------------------------------------");
        System.out.println("\t\t\t\t\t\t\t\t\t\tTop 3 Players");
        System.out.println("\t\t\t\t\t\t\t------------------------------------------------------------\n");

        if (rankedPlayers.head == null)
        {
            System.out.println("\t\t\t\t\t\t\tNo Players Found.");
            return;
        }

        Node current = rankedPlayers.head;

        System.out.printf("\t\t\t\t\t\t\t\t%-13s%-20s%s\n\n", "Rank", "Player Name", "Total Points");

        for (int rank = 1; current != null && rank <= 3; rank++)
        {
            Player player = (Player) current.data;

            System.out.printf("\t\t\t\t\t\t\t\t %-14d%-22s%.2f%n", rank, player.getUsername(), player.getTotalPoints());

            current = current.next;
        }
    }
    void calculatePrize()
    {
        if (rankedPlayers.head == null)
        {
            firstPlacePrize = 0;
            return;
        }

        Player winner = (Player) rankedPlayers.head.data;
        double winnerPoints = winner.getTotalPoints();

        if (winnerPoints > 100)
            firstPlacePrize = 20000;
        else if (winnerPoints >= 90)
            firstPlacePrize = 10000;
        else if (winnerPoints >= 70)
            firstPlacePrize = 5000;
        else
            firstPlacePrize = 2000;

        winner.setBudget(winner.getBudget() + firstPlacePrize);
    }
    void showResults()
    {
        if(data.transactionsHistory.head == null)
        {
            System.out.println("\t\t\t\t\t\t\t------------------------------------------------------------");
            System.out.println("\t\t\t\t\t\t\t\t\t\tTop 3 Players");
            System.out.println("\t\t\t\t\t\t\t------------------------------------------------------------\n");
            System.out.println("\t\t\t\t\t\t\t\t\t  Competition Not Started.");
            return;
        }

        buildRanking();
        sortPlayers();
        displayTop3();
        calculatePrize();

        System.out.println("\n\t\t\t\t\t\t\t\t\t\033[32mPrize For The Winner : " + firstPlacePrize + "\033[0m");
    }
}
class TransactionsHistorty
{
    private String playerUsername;
    private int playerId;

    private String storeUsername;
    private int storeId;

    private String productUsername;
    private int productId;
    private double productPrice;

    private String transactionType;
    private String transactionDate;
    private String transactionTime;


    public void setPlayerUsername(String playerUsername)
    {
        this.playerUsername = playerUsername;
    }
    public void setPlayerId(int playerId)
    {
        this.playerId = playerId;
    }
    public void setStoreUsername(String storeUsername)
    {
        this.storeUsername = storeUsername;
    }
    public void setStoreId(int storeId)
    {
        this.storeId = storeId;
    }
    public void setProductUsername(String productUsername)
    {
        this.productUsername = productUsername;
    }
    public void setProductId(int productId)
    {
        this.productId = productId;
    }
    public void setProductPrice(double productPrice)
    {
        this.productPrice = productPrice;
    }
    public void setTransactionType(String transactionType)
    {
        this.transactionType = transactionType;
    }
    public void setTransactionDate()
    {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
        transactionDate = LocalDate.now().format(formatter);
    }
    public void setTransactionTime()
    {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("hh:mm:ss a");
        transactionTime = LocalTime.now().format(formatter);
    }


    public String getPlayerUsername()
    {
        return playerUsername;
    }
    public int getPlayerId()
    {
        return playerId;
    }
    public String getStoreUsername()
    {
        return storeUsername;
    }
    public int getStoreId()
    {
        return storeId;
    }
    public String getProductUsername()
    {
        return productUsername;
    }
    public int getProductId()
    {
        return productId;
    }
    public double getProductPrice()
    {
        return productPrice;
    }
    public String getTransactionType()
    {
        return transactionType;
    }
    public String getTransactionDate()
    {
        return transactionDate;
    }
    public String getTransactionTime()
    {
        return transactionTime;
    }


    public static void showAllTransactionsHistory(SinglyLinkedList transactionsHistory)
    {
        System.out.print("\033c");

        Node current = transactionsHistory.head;

        System.out.println("\n\t\t\t\t\t\t\t\t\t   Transactions Historty\n\n");
        System.out.println("--------------------------------------------------------------------------------------------------------------------------------------------------------------------------");
        System.out.printf("| %-15s| %-13s| %-16s| %-14s| %-17s| %-15s| %-18s| %-20s| %s\n",
                           "Store Name", "Store ID", "Player Name", "Player ID",
                           "Product Name", "Product ID", "Product Price", "Transaction Type", "Date & Time");
        System.out.println("--------------------------------------------------------------------------------------------------------------------------------------------------------------------------\n");

        while(current != null)
        {
            TransactionsHistorty transaction = (TransactionsHistorty)current.data;

            System.out.printf("| %-15s| %-13s| %-16s| %-14s| %-17s| %-15s| %-18s| %-20s| %s\n",
                              transaction.storeUsername,
                              transaction.storeId,
                              transaction.playerUsername,
                              transaction.playerId,
                              transaction.productUsername,
                              transaction.productId,
                              transaction.productPrice,
                              transaction.transactionType,
                              transaction.transactionDate + "  " + transaction.transactionTime);

            current = current.next;
        }

        System.out.println("\n--------------------------------------------------------------------------------------------------------------------------------------------------------------------------\n\n");
    }
    public static void showPlayerTransactionsHistory(SinglyLinkedList transactionsHistory, int playerId)
    {
        System.out.print("\033c");

        Node current = transactionsHistory.head;

        
        System.out.println("\n\t\t\t\t\t\t\t\t\t   Transactions Historty\n\n");
        System.out.println("--------------------------------------------------------------------------------------------------------------------------------------------------------------------------");
        System.out.printf("| %-15s| %-13s| %-16s| %-14s| %-17s| %-15s| %-18s| %-20s| %s\n",
                           "Store Name", "Store ID", "Player Name", "Player ID",
                           "Product Name", "Product ID", "Product Price", "Transaction Type", "Date & Time");
        System.out.println("--------------------------------------------------------------------------------------------------------------------------------------------------------------------------\n");

        while(current != null)
        {
            TransactionsHistorty transaction = (TransactionsHistorty)current.data;

            if(transaction.playerId == playerId)
            {
                System.out.printf("| %-15s| %-13s| %-16s| %-14s| %-17s| %-15s| %-18s| %-20s| %s\n",
                                  transaction.storeUsername,
                                  transaction.storeId,
                                  transaction.playerUsername,
                                  transaction.playerId,
                                  transaction.productUsername,
                                  transaction.productId,
                                  transaction.productPrice,
                                  transaction.transactionType,
                                  transaction.transactionDate + "  " + transaction.transactionTime);

            }

            current = current.next;
        }

        System.out.println("\n--------------------------------------------------------------------------------------------------------------------------------------------------------------------------\n\n");
    }

    public static void recordTransaction(DataManagement data, Player player, Store store, Product product, String type)
    {
        TransactionsHistorty transaction = new TransactionsHistorty();

        transaction.setPlayerId(player.getId());
        transaction.setPlayerUsername(player.getUsername());

        transaction.setStoreId(store.getId());
        transaction.setStoreUsername(store.getName());

        transaction.setProductId(product.getId());
        transaction.setProductUsername(product.getName());
        transaction.setProductPrice(product.getCurrentPrice());

        transaction.setTransactionType(type);
        transaction.setTransactionDate();
        transaction.setTransactionTime();

        data.transactionsHistory.append(transaction);
    }

}
class Auction
{
    private static class Node
    {
        Player bidder;
        double amount;
        Node next;

        Node (Player bidder, double amount)
        {
            this.bidder = bidder;
            this.amount = amount;
        }
    }

    private Product product;
    private Node front, rear;
    private double highestBid;
    private Player winner;
    private boolean open = true;
    
    public Product getProduct()
    {
        return product;
    }
    public double getHighestBid()
    {
        return highestBid;
    }


    public Auction(Product product, double startPrice)
    {
        this.product = product;
        this.highestBid = (startPrice > 0) ? startPrice : (product != null ? product.getCurrentPrice() : 0.0);
    }
    public boolean placeBid(Player bidder, double amount)
    {
        if (!open || amount <= highestBid || amount > bidder.getBudget())
            return false;

        highestBid = amount;
        winner = bidder;

        Node n = new Node(bidder, amount);

        if (rear == null)
            front = rear = n;
        else
        {
            rear.next = n ;
            rear = n ;
        }

        return true;    
    }
    public void placeBids()
    {
        Node curr = front;
        while (curr != null)
        {
            System.out.println("\t\t\t\t\t\t\t" + curr.bidder.getUsername() + " : " + curr.amount);
            curr = curr.next;
        }
    }
    public String closeAuction()
    {
        open = false;

        while (front != null)
            front = front.next;

        rear = null;

        if (winner != null)
        {
            if (winner.getBudget() < highestBid)  
                return "Winner Can't Pay Anymore.";

            double oldPrice = product.getCurrentPrice(); 
            product.setCurrentPrice(highestBid);
            winner.buyProduct(product);
            product.setCurrentPrice(oldPrice);

            return "Winner : " + winner.getUsername() + "| Price : " + highestBid;
        }

        return " No bids. Price : " + (product != null ? product.getCurrentPrice() : highestBid);
    }
}

class Node
{
    Object data;
    Node next;

    public Node(Object data) 
    {
        this.data = data;
        this.next = null;
    }
}
class SinglyLinkedList
{
    Node head;
    Node tail;

    public SinglyLinkedList()
    {
        this.head = null;
        this.tail = null;
    }

    public void append(Object data)
    {
        Node newNode = new Node(data);

        if(head == null)
        {
            head = newNode;
            tail = newNode;
        }
        else
        {
            tail.next = newNode;
            tail = newNode;
        }
    }
    public void remove(Object data)
    {
        if (head == null)
            return;

        if (head.data == data)
        {
            head = head.next;

            if (head == null)
                tail = null;

            return;
        }

        Node current = head;

        while (current.next != null)
        {
            if (current.next.data == data)
            {
                if (current.next == tail)
                    tail = current;

                current.next = current.next.next;

                return;
            }

            current = current.next;
        }

        return;
    }
    public Object getItem(int index)
    {
        Node current = head;

        for (int i = 0; i < index; i++)
            current = current.next;

        return current.data;
    }
    public int getLength()
    {
        Node current = head;
        int counter = 0;

        while(current != null)
        {
            current = current.next;
            counter++;
        }

        return counter;
    }
}
class Stack
{
    private DataManagement data;
    private SinglyLinkedList popsList;
    private int top;
    private TransactionsHistorty lastTransaction;
    private boolean isRemovedFromHistory;

    public Stack(DataManagement data)
    {
        this.data = data;
        popsList = new SinglyLinkedList();
        this.top = -1;
    }


    public TransactionsHistorty getLastTransaction()
    {
        return lastTransaction;
    }
    public boolean getIsRemovedFromHistory()
    {
        return isRemovedFromHistory;
    }


    public void saveLastTransaction(TransactionsHistorty transaction)
    {
        lastTransaction = transaction;
        isRemovedFromHistory = false;
    }
    public void push()
    {
        if (!isRemovedFromHistory || popsList.head == null)
            return;

        data.transactionsHistory.append(lastTransaction);
        popsList.remove(lastTransaction);
        top--;
        isRemovedFromHistory = false;
    }
    public void pop()
    {
        if (isRemovedFromHistory || lastTransaction == null)
            return;

        data.transactionsHistory.remove(lastTransaction);
        popsList.append(lastTransaction);
        top++;
        isRemovedFromHistory = true;
    }

    public boolean isEmpty()
    {
        return top == -1;
    }
}