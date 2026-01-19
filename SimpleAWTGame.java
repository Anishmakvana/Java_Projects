import java.awt.*;
import java.awt.event.*;

public class SimpleAWTGame extends Frame implements KeyListener,Runnable{
    private int paddleX=100;
    private final int paddleY=400;
    private final int paddleWidth=80;
    private final int paddleHeight=15;
    private boolean leftPressed=false;

    private boolean rightPressed=false;
    private Thread gameThread;

    public SimpleAWTGame(){
        setTitle("Simple AWT Game");
        setSize(500,500);
        setVisible(true);
        addKeyListener(this);

        addWindowListener(new WindowAdapter(){
            public void windowClosing(WindowEvent e){
                System.exit(0);
            }
            });

            gameThread=new Thread(this);
            gameThread.start();
        }
    @Override
    public void run(){
        while(true){
            updateGame();
            repaint();
            try{
                Thread.sleep(10);
            }catch(InterruptedException e){
                e.printStackTrace();
            }
        }
    }
private void updateGame(){
        if(leftPressed && paddleX>0){
            paddleX-=3;
        }
        if(rightPressed && paddleX<getWidth() -paddleWidth){
            paddleX+=3;
        }
}

@Override
    public void paint(Graphics g){
        g.setColor(Color.WHITE);
        g.fillRect(0,0,getWidth(),getHeight());
        g.setColor(Color.BLUE);
        g.fillRect(paddleX,paddleY,paddleWidth,paddleHeight);
    }

    @Override

    public void keyPressed(KeyEvent e){
        if(e.getKeyCode()==KeyEvent.VK_LEFT || e.getKeyCode()==KeyEvent.VK_A){
            leftPressed=true;
        }
        if(e.getKeyCode()==KeyEvent.VK_RIGHT||e.getKeyCode()==KeyEvent.VK_D){
            rightPressed=true;
        }
    }
    @Override
public void keyTyped(KeyEvent e){

}
@Override
public void keyReleased(KeyEvent e) {
    if(e.getKeyCode() == KeyEvent.VK_LEFT || e.getKeyCode() == KeyEvent.VK_A){
        leftPressed = false;
    }
    if(e.getKeyCode() == KeyEvent.VK_RIGHT || e.getKeyCode() == KeyEvent.VK_D){
        rightPressed = false;
    }
}

    public static void main(String[] args){
        new SimpleAWTGame();
    }
} 
