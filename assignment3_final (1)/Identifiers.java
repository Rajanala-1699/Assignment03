import TreePackage.*;
import java.io.*;
import java.util.*;

    
public class Identifiers
{

    public static void main(String args[])
    {
        String fileName = getFileName();
        System.out.println();
        
        BinarySearchTree<String> unique = getPossibleIds(fileName);
        
        // step 32 - print identifiers using inorder iterator
        Iterator<String> iter = unique.getInorderIterator();
        while (iter.hasNext())
            System.out.print(iter.next() + " ");
        System.out.println();
    }
   
    private static BinarySearchTree<String> getPossibleIds(String theFileName)
    {
        Scanner input;
        String inString = "";
        BinarySearchTree<String> possible = new BinarySearchTree<String>();
        
        try
        {
            input = new Scanner(new File(theFileName));

            // step 29 - loop to read lines from the file
            while (input.hasNextLine())
            {
                // step 30 - read line and create StringTokenizer
                String line = input.nextLine();
                StringTokenizer st = new StringTokenizer(line, " \t\r\n+-*/;=");

                // step 31 - get tokens and add to BST
                while (st.hasMoreTokens())
                {
                    String token = st.nextToken();

                    if (!token.contains("#") && !token.contains("@") &&
                        !token.contains("!") && !token.contains("{") &&
                        !token.contains("}"))
                    {
                        possible.add(token);
                    }
                }
            }
        }
        catch(IOException e)
        {
            System.out.println("There was an error with System.in");
            System.out.println(e.getMessage());            
        }
            
        return possible;
                                    
    }
       
    private static String getFileName()
    {
        Scanner input;
        String inString = "data.txt";
        
        try
        {
            input = new Scanner(System.in);
            
            System.out.println("Please enter the name of the file:");
            inString = input.next();            
        }
        catch(Exception e)
        {
            System.out.println("There was an error with System.in");
            System.out.println(e.getMessage());
            System.out.println("Will try the default file name data.txt");
        }
            
        return inString;
                                    
    }
}
