package com.devstack.lms;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.IntStream;

public class Demo {
    public static void main(String[] args) throws IOException {
        Library library = new Library();

        List<LibraryItems> itemsList = LibraryIO.loadItemFromFile("itemList.lms");
        for(LibraryItems items : itemsList){
            library.addItem(items);
        }

        List<User> userList = LibraryIO.loadUserFromFile("userList.lms");
        for(User user : userList){
            library.addUser(user);
        }

        Map<String,String> borrowedItemList = LibraryIO.loadBorrowedItemsFromFile("borrowedItemList.lms");
        for (Map.Entry<String,String> entry : borrowedItemList.entrySet()){
            library.getBorrowedItems().put(entry.getKey(),entry.getValue());
        }

        System.out.println("Library Items:");
        itemsList.forEach(item -> System.out.println(item.getTitle()+"\t"+item.getAuthor()+"\t"+item.getSerialNumber()));

        System.out.println("\nUser List:");
        userList.forEach(user -> System.out.println(user.getName()));

        System.out.println("\nBorrowed Items:");
        borrowedItemList.forEach((serialNumber, userName) -> System.out.println("Serial Number: "+ serialNumber + ", Borrowed by: " + userName));

        boolean exit = false;
        while (!exit) {
            System.out.println("\n\nLibrary Menu:\n\n");
            System.out.println("1. Create an Items");
            System.out.println("2. Create an User");
            System.out.println("3. Borrow an Item");
            System.out.println("4. Return an Item");
            System.out.println("5. Exit");
            System.out.print("\n\nEnter your choice:");

            BufferedReader mainOption = new BufferedReader(new InputStreamReader(System.in));
            int mainChoiceString;
            try {
                mainChoiceString = Integer.parseInt((mainOption.readLine()));
            } catch (NumberFormatException e) {
                System.out.println(e.getMessage());
                continue;
            }

            if (mainChoiceString==1){
                System.out.println("\n\nCreating an Item:\n");
                System.out.println("Which item do you want to create?\n1.Book\n2.Magazine");

                BufferedReader itemOption = new BufferedReader(new InputStreamReader(System.in));
                int itemChoice = Integer.parseInt(itemOption.readLine());

                if(itemChoice==1){
                    System.out.println("Enter Book Title:");
                    String bookTitle = new BufferedReader(new InputStreamReader(System.in)).readLine();

                    System.out.println("Enter Book Author:");
                    String bookAuthor = new BufferedReader(new InputStreamReader(System.in)).readLine();

                    System.out.println("Enter Book Serial Number:");
                    String bookSerialNumber = new BufferedReader(new InputStreamReader(System.in)).readLine();

                    for (LibraryItems item : library.getLibraryItems()){
                        if(Objects.equals(item.getSerialNumber(),bookSerialNumber)){
                            System.out.println("Item with this serial number already exists!");
                            continue;
                        }
                    }
                    LibraryItems createBook = new Book(bookTitle, bookAuthor, bookSerialNumber);
                    library.addItem(createBook);
                    System.out.println("Book created successfully!");
                } else if (itemChoice == 2) {
                    System.out.println("Enter Magazine Title:");
                    String magazineTitle = new BufferedReader(new InputStreamReader(System.in)).readLine();

                    System.out.println("Enter Magazine Author:");
                    String magazineAuthor = new BufferedReader(new InputStreamReader(System.in)).readLine();

                    System.out.println("Enter Magazine Serial Number:");
                    String magazineSerialNumber = new BufferedReader(new InputStreamReader(System.in)).readLine();

                    for (LibraryItems item : library.getLibraryItems()){
                        if(Objects.equals(item.getSerialNumber(),magazineSerialNumber)){
                            System.out.println("Item with this serial number already exists!");
                            continue;
                        }
                    }
                    LibraryItems createMagazine = new Magazine(magazineTitle, magazineAuthor, magazineSerialNumber);
                    library.addItem(createMagazine);
                    System.out.println("Magazine created successfully!");
                }
            } else if (mainChoiceString==2) {
                System.out.println("\n\nCreating a User:\n");
                System.out.println("Enter User Name:");

                String userName = new BufferedReader(new InputStreamReader(System.in)).readLine();

                boolean exists = false;
                for (User user : library.getUserList()) {
                    if (user.getName().equalsIgnoreCase(userName)) {
                        exists = true;
                        break;
                    }
                }

                if (exists) {
                    System.out.println("User already exists!");
                } else {
                    User newUser = new User(userName);
                    library.addUser(newUser);
                    System.out.println("User created successfully!");
                }
            } else if (mainChoiceString==3) {
                System.out.println("\n\nBorrowing an Item:\n\n");
                System.out.println("Which user is borrowing the item?");
                IntStream.range(0, library.getUserList().size()).forEach(index -> System.out.println((index) + "." + library.getUserList().get(index).getName()));
                int userIndex = Integer.parseInt(new BufferedReader(new InputStreamReader(System.in)).readLine());
                System.out.println("Enter serial number of the item to borrow:");
                String serialNumberToBorrow = new BufferedReader(new InputStreamReader(System.in)).readLine();
                library.borrowItem(serialNumberToBorrow, library.getUserList().get(userIndex));
            } else if (mainChoiceString==4) {
                System.out.println("\n\nReturning an Item:\n");

                if (library.getBorrowedItems().isEmpty()) {
                    System.out.println("No borrowed items to return.");
                    continue;
                }

                System.out.println("Borrowed Items:");
                library.getBorrowedItems().forEach((serial, user) ->
                        System.out.println("Serial Number: " + serial + " | Borrowed by: " + user)
                );

                System.out.println("\nEnter serial number to return:");
                String serialNumberToReturn = new BufferedReader(new InputStreamReader(System.in)).readLine();

                if (library.getBorrowedItems().containsKey(serialNumberToReturn)) {
                    library.getBorrowedItems().remove(serialNumberToReturn);
                    LibraryIO.saveBorrowedItemsToFile(
                            library.getBorrowedItems(),
                            "borrowedItemList.lms"
                    );
                    System.out.println("Item returned successfully!");
                } else {
                    System.out.println("Invalid serial number or item not borrowed.");
                }
            } else if (mainChoiceString==5) {
                exit = true;
            }else {
                System.out.println("Invalid option. Please try again.");
            }
        }

//        LibraryItems book1 = new Book( "1984", "George Orwell", "8001");
//        LibraryItems book2 = new Book( "Sample Book", "Henry Alex", "8002");
//        LibraryItems magazine1 = new Book( "Time", "Various", "M001");
//        LibraryItems magazine2 = new Book( "Sample magazine", "John Doe", "M002");
//
//        library.addItem(book1);
//        library.addItem(book2);
//        library.addItem(magazine1);
//        library.addItem(magazine2);
//
//        User user1 = new User("Alise");
//        User user2 = new User("Bob");
//
//        library.addUser(user1);
//        library.addUser(user2);

//        System.out.println("Library Items:");
//        library.getLibraryItems().forEach(item -> System.out.println(item.getTitle()+"\t"+item.getAuthor()+"\t"+item.getSerialNumber()));
//        System.out.println("\nUsers:");
//        library.getUserList().forEach(user -> System.out.println(user.getName()));

        LibraryIO.saveItemToFile(library.getLibraryItems(), "itemList.lms");
        LibraryIO.saveUserToFile(library.getUserList(),"userList.lms");
        LibraryIO.saveBorrowedItemsToFile(library.getBorrowedItems(),"borrowedItemList.lms");
    }
}
