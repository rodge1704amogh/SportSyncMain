package com.sport.view.AdminView;
import com.sport.view.Shared.*;import javafx.scene.control.*;import javafx.scene.layout.*;import javafx.geometry.Insets;
public class VerificationDeskView implements Runnable{
 public void run(){VBox p=Cinema.page("ADMIN • TRUST & SAFETY","Verification Desk","Review coach KYC and partner venue onboarding requests. Approvals immediately unlock their dashboards in this demo session.");p.getChildren().add(Cinema.topBack(()->new AdminDashboardView().run(),"Admin dashboard"));
 p.getChildren().add(request("COACH KYC",DemoState.coachSubmitted,DemoState.coachApproved,"Coach professional verification",()->{DemoState.approve("COACH");run();}));
 p.getChildren().add(request("PARTNER + VENUE",DemoState.partnerSubmitted,DemoState.partnerApproved,"Business and venue verification",()->{DemoState.approve("PARTNER");run();}));
 BorderPane root=new BorderPane();root.setCenter(Cinema.scroll(p));Cinema.scene(root); }
 private VBox request(String type,boolean submitted,boolean approved,String detail,Runnable approve){VBox c=Cinema.card();HBox h=new HBox(15);h.setPadding(new Insets(4));Label st=Cinema.label(approved?"VERIFIED":submitted?"PENDING REVIEW":"NO REQUEST",14,approved?Cinema.GREEN:submitted?Cinema.GOLD:Cinema.MUTED);VBox txt=new VBox(5,Cinema.label(type,15,Cinema.TEXT),Cinema.label(detail,12,Cinema.MUTED));Region r=new Region();HBox.setHgrow(r,Priority.ALWAYS);Button b=Cinema.button(approved?"Approved":submitted?"Approve Request":"Waiting",approved?Cinema.GREEN:Cinema.GOLD);b.setDisable(!submitted||approved);b.setOnAction(e->approve.run());h.getChildren().addAll(txt,r,st,b);c.getChildren().add(h);return c;}
}
