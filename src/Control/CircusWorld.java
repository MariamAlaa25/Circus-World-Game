package Control;


import Model.BarObject1;
import Model.GameIterator;
import Model.IStrategy;
import Model.ImageObject;
import Model.Shape;
import Model.ShapeFactory;
import Model.observingscore;
import java.util.LinkedList;
import java.util.List;
import eg.edu.alexu.csd.oop.game.GameObject;
import eg.edu.alexu.csd.oop.game.World;
import java.awt.Color;

public class CircusWorld implements World {
    private int score = 0;
  observingscore o=new observingscore(this);
    private  long startTime = System.currentTimeMillis();
    private final int width ;
    private final int height;
    private final List<GameObject> constant = new LinkedList<GameObject>();
    private final List<GameObject> moving = new LinkedList<GameObject>();
    private final List<GameObject> control = new LinkedList<GameObject>();
    private List<GameObject> left = new LinkedList<GameObject>();
    private List<GameObject> right = new LinkedList<GameObject>();
    private IStrategy strategy;
    private int j = 0;
    private int k = 0;
    boolean timeout;
    GameObject m;
    private ShapeFactory F;
    public CircusWorld(IStrategy s, int screenWidth, int screenHeight) {
        F = ShapeFactory.getInstance();//use singelton
        strategy = s;
        width = screenWidth;
        height = screenHeight;
        ImageObject bc =new ImageObject(width/1000,height/1000,"/bc.png");
        constant.add(bc);
        F.getInstance();
        control.add(F.getshape(screenWidth / 3, (int) (screenHeight * 0.6), "newcolwn1"));
        BarObject1 b1=new BarObject1(0, 50, 250, true, Color.WHITE);
        BarObject1 b2=new BarObject1(width - 250, 50, 250, true, Color.WHITE);
        constant.add(b1);
        constant.add(b2);
        for (int i = 0; i < strategy.gettotalnumberofplates(); i++) {

            Shape p= (Shape) F.getshape( -200* i, 41, "plate"); 
            
                moving.add(p);
               
             j=i+1;
        }
        for (int i = 0; i <  strategy.getnumberofbomb(); i++) {
       
            Shape p1= (Shape) F.getshape(-200 * j, 15, "bomb"); 
                 moving.add(p1);
                 j++;
        }
    
        for (int i = 0; i <  strategy.gettotalnumberofplates(); i++) {
            Shape p = (Shape) F.getshape(width + 70 *(4*i) , 41, "plate");
           p.setLOrRBar(1);
           moving.add(p);                 
           k=i+1;
        }
        
        for (int i = 0; i <  strategy.getnumberofbomb(); i++) {
  
            Shape p1= (Shape) F.getshape(width+90* (4* k), 15, "bomb"); 
          
            
            p1.setLOrRBar(1);
          
           moving.add(p1);
           k++;
           
        }
    }
 public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }
    private boolean intersect(GameObject o1, GameObject o2) {
        return (Math.abs((o1.getX() + o1.getWidth() / 2) - (o2.getX() + o2.getWidth() / 2)) <= o1.getWidth()) && (Math.abs((o1.getY() + o1.getHeight() / 2) - (o2.getY() + o2.getHeight() / 2)) <= o1.getHeight());
    }
  private boolean Intersectleft(GameObject o) {
        ImageObject clown = (ImageObject) control.get(0);
        return (Math.abs(clown.getX() - o.getX()) <= 30&&clown.getY() - o.getY() >= 10 && clown.getY() - o.getY() <= 12);
    }

    private boolean Intersectright(GameObject o) {
        ImageObject clown = (ImageObject) control.get(0);
        return (Math.abs(clown.getX() + clown.getWidth() - (o.getWidth()*2)) <= o.getX() && (clown.getX() + clown.getWidth() >= o.getX())
                && (clown.getY() - o.getY() >= 10 && clown.getY() - o.getY() <= 12));
    }
    @Override
    public boolean refresh() {
        
         timeout = System.currentTimeMillis() - startTime >  strategy.getTimeout(); // time end and game over
        GameObject clown = control.get(0);
        GameIterator iterator=new GameIterator(moving) ;
           while(iterator.hasNext()) {
             m = iterator.next();
            Shape p = (Shape) m;
               movingcriteria(p);
            

            if (m.getY() > height) {
                 moving.remove(p);
                p.setCurrentState(new barState(p));
                p.setY(43);
                 if (p.getPath().equals("/bomb.png")) {
                        p.setY(15);
                    }
                if (p.getLOrRBar() == 0) {
                    p.setX(-150* j);
                    j++;
                } else {
                    p.setX(width + 200 * k);
                    k++;
                }
                moving.add(p);
                           }
            updateLeft();
            updateright();
        
            if (left.size() == strategy.getmaxnumofplates()) {
                return false;
            }
            if (right.size() ==strategy.getmaxnumofplates()) {
                return false;
            }
        }
        return !timeout;   //if timeout=true, return false => Game Over
    }
    
    public void movingcriteria(Shape p){
        GameObject clown = control.get(0);
            int x = m.getX();
            int y = m.getY();
            y = y + (int) (Math.random() * 3000) % 5;
         
                  if (p.getLOrRBar() == 0) {//left
                         x = x + strategy.getSpeed();
             
                 if (m.getX() + 150 > width/ 2 ) {
                    p.setCurrentState(new FallingState(p));
                }        
        }
                  else{//RIGHT
               x = x -  strategy.getSpeed();
                    
               
                  if (m.getX() < width - 290) {
                    p.setCurrentState(new FallingState(p)); 
                }
           }
            p.getCurrentState().move(x, y);
            if (left.isEmpty()) {
                if (Intersectleft(m)) {
                    if(p.getPath().equals("/bomb.png"))
                    {  
                        bombIntersect();
                    }
                    else{
                    moving.remove(m);
                    p.setC((ImageObject) clown);
                    p.setY(clown.getY() - p.getHeight());
                    p.setHorizontal(true);
                    p.setType(1);
                    control.add(m);
                    left.add(m);
                    }
                }
            } else {
                if (intersect(m, left.get(left.size() - 1))) {
                    if(p.getPath().equals("/bomb.png"))
                    {     
                        bombIntersect();
                    } 
                    
                    else{
                    moving.remove(m);
                    p.setC((ImageObject) clown);
                    p.setY(left.get(left.size() - 1).getY() - p.getHeight());
                    p.setHorizontal(true);
                    p.setType(1);
                    control.add(m);
                    left.add(m);}
                }
            }
            if (right.isEmpty()) {
                if (Intersectright(m)) {
                     if(p.getPath().equals("/bomb.png"))
                    {    
                        bombIntersect();
                    }
                     else{
                    moving.remove(m);
                    p.setC((ImageObject) clown);
                    p.setY(clown.getY() - p.getHeight());
                    p.setHorizontal(true);
                    p.setType(2);
                    control.add(m);
                    right.add(m);
                     }
                }
            } else {
                if (intersect(m, right.get(right.size() - 1))) {
                     if(p.getPath().equals("/bomb.png"))
                    {  
                        bombIntersect();
                    }
                     else{
                    moving.remove(m);
                    p.setC((ImageObject) clown);
                    p.setY(right.get(right.size() - 1).getY() - p.getHeight());
                    p.setHorizontal(true);
                    p.setType(2);
                    control.add(m);
                    right.add(m);
                     }
                }
            }
    }

     @Override
    public int getSpeed() {
        return 10;
    }

    @Override
    public int getControlSpeed() {
        return 20;
    }

    @Override
    public List<GameObject> getConstantObjects() {
        return constant;
    }

    @Override
    public List<GameObject> getMovableObjects() {
        return moving;
    }

    @Override
    public List<GameObject> getControlableObjects() {
        return control;
    }

    @Override
    public int getWidth() {
        return width;
    }

    @Override
    public int getHeight() {
        return height;
    }

    @Override
    public String getStatus() {
        return "Score=" + score + "   |   Time=" + Math.max(0, ( strategy.getTimeout() - (System.currentTimeMillis() - startTime)) / 1000);	// update status
    }

  

    private void updateLeft() {
        int l=left.size();
        if (l >= 3) {
            Shape p1 = (Shape) left.get(l - 1);
            Shape p2 = (Shape) left.get(l - 2);
            Shape p3 = (Shape) left.get(l- 3);
            if (p1.getPath().equals(p2.getPath()) && p2.getPath().equals(p3.getPath())) {
                left.remove(l - 1);
                left.remove(l- 1);
                left.remove(l - 1);
                control.remove(p1);
                control.remove(p2);
                control.remove(p3);
                o.update();
                
            }
        }
    }

    private void updateright() {
     int r=right.size();
        if ( r>= 3) {
            Shape p1 = (Shape) right.get(r - 1);
            Shape p2 = (Shape) right.get(r - 2);
            Shape p3 = (Shape) right.get(r - 3);
            if (p1.getPath().equals(p2.getPath()) && p2.getPath().equals(p3.getPath())) {
                right.remove(r - 1);
                right.remove(r - 1);
                right.remove(r - 1);
                control.remove(p1);
                control.remove(p2);
                control.remove(p3);
                o.update();
              
            }
        }
    }
    private boolean bombIntersect()
    { 
                       moving.remove(m);
                        moving.clear();
                        startTime =0;
                        return timeout;
    }
    
}

