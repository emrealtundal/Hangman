public class Queue {
    private int rear,front;
    private Object[] elements;

    public Queue(int capacity){
        elements=new Object[capacity];
        rear=-1;
        front=0;
    }
    public void Enqueue(Object data){
        if(isFull()){
            System.out.println("Queue is full!");
        }else{
            rear++;
            elements[rear]=data;
        }
    }
    public Object Dequeue(){
        if(isEmpty()){
            System.out.println("Queue is empty!");
            return null;
        }
        else{
            Object returnData = elements[front];
            elements[front]=null;
            front++;
            return returnData;
        }
    }
    public Object Peek(){
        if(isEmpty()){
            System.out.println("Queue is empty!");
            return null;
        }
        else{
            return elements[front];
        }
    }

    public boolean isEmpty(){
        return rear<front;
    }
    public boolean isFull(){
        return elements.length==rear+1;
    }
    public int Size(){
        return rear-front+1;
    }
}
