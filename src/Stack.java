public class Stack {
    private int top;
    private Object[]elements;

    public Stack(int capacity){
        elements = new Object[capacity];
        top=-1;
    }
    public int Size(){
        return top+1;
    }
    public boolean isFull(){
        return elements.length == top+1;
    }
    public boolean isEmpty(){
        return Size() == 0;
    }
    public void Push(Object data){
        if(isFull()){
           System.out.println("Stack overflow!");
        }
        else{
            top++;
            elements[top]=data;
        }
    }
    public Object Pop(){
        if(isEmpty()){
            System.out.println("Stack is empty!");
            return null;
        }
        else{
            Object returnData = elements[top];
            elements[top]=null;
            top--;
            return returnData;
        }
    }
    public Object Peek(){
        if(isEmpty()){
            System.out.println("Stack is empty!");
            return null;
        }
        else{
            return elements[top];
        }
    }

}
