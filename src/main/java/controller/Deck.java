package controller;
import model.*;

import java.util.Random;

public class Deck{
    private Queue<Card> drawQueue = new Queue<>();
    private Stack<Card> discardPile = new Stack<>();
    private final Random random = new Random();

    public void initDesk(){
        drawQueue=new Queue<>();
        discardPile=new Stack<>();
        Card[] cards =buildCart();
        shuffle(cards,cards.length);
        enqueueAll(cards,cards.length);
    }
    private Card[] buildCart(){
        Card[] cards = new Card[108];
        Color[] colors = {Color.BLUE,Color.GREEN,Color.RED,Color.YELLOW};
        int index =0;
        for(Color color:colors){
            cards[index++]= new Card(color,CardType.NUMBER,0);
            for(int value=1 ; value<= 9;value++){
                cards[index++]= new Card(color,CardType.NUMBER,value);
                cards[index++]= new Card(color,CardType.NUMBER,value);
            }
            for (int i = 0; i < 2; i++) {
                cards[index++]= new Card(color,CardType.SKIP,20);
                cards[index++]= new Card(color,CardType.REVERSE,20);
                cards[index++]= new Card(color,CardType.DRAW_TWO,20);
            }
        }
        for (int i = 0; i < 4; i++) {
            cards[index++] = new Card(Color.NONE, CardType.WILD, 50);
            cards[index++] = new Card(Color.NONE, CardType.WILD_DRAW_FOUR, 50);
        }
        return cards;
    }


    private void shuffle(Card[] cards,int count){
        for (int i = count-1; i >0 ; i--) {
            int j =random.nextInt(i+1);
            Card temp = cards[i];
            cards[i] = cards[j];
            cards[j] = temp;
        }
    }

    private void dealInitialHand(Player player){
        for (int i = 0; i < 7; i++) {
          player.getHand().addLast(drawCard());
        }
    }
    private void enqueueAll(Card[] cards, int count) {
        for (int i = 0; i < count; i++) {
            drawQueue.enqueue(cards[i]);
        }
    }
    private Card drawCard(){
        if(drawQueue.isEmpty()){
            reshuffleDrawQueue();
        }
        if(drawQueue.isEmpty()){
            return null;
        }
        return drawQueue.dequeue();
    }


    private void reshuffleDrawQueue(){
        Card[] cards =new Card[drawQueue.size()];
        for (int i = 0; i < drawQueue.size(); i++) {
            cards[i]=drawQueue.dequeue();
        }
        shuffle(cards,drawQueue.size());
        enqueueAll(cards,drawQueue.size());
    }
    private  void rebuildFromDiscardPile(){
        if(discardPile.size()<=1) {
            return;
        }
        Card topCard =discardPile.pop();
        Card[] cards =new Card[discardPile.size()];
        Card card =discardPile.pop();
        for (int i = 0; i < discardPile.size(); i++) {
            if(card.getType()==CardType.WILD||card.getType()==CardType.WILD_DRAW_FOUR||card.getType()==CardType.W){
                card.setColor(Color.NONE);
            }
            cards[i] = card;
        }
        shuffle(cards,discardPile.size());
        enqueueAll(cards,discardPile.size());
        discardPile.push(topCard);

    }
    private Card placeStartingCard(){
        Card card=drawCard();
        while (card.getType()==CardType.WILD_DRAW_FOUR){
            drawQueue.enqueue((card));
            reshuffleDrawQueue();
            card=drawCard();
        }
        discardPile.push(card);
        return card;
    }
    public void playToDiscard(Card card) {
        discardPile.push(card);
    }

    public Card getTopCard() {
        return discardPile.isEmpty() ? null : discardPile.peek();
    }

    public int getDrawCount() { return drawQueue.size(); }
    public int getDiscardCount() { return discardPile.size(); }

}