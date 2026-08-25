package com.sport.view.Shared;

import java.util.*;

public final class DemoState {
 public static boolean coachSubmitted=false, coachApproved=false, partnerSubmitted=false, partnerApproved=false, venueAdded=false, paymentDone=false;
 public static String coachName="Rohan Mehta", partnerName="Rajesh Patil", venueName="Turf Arena Baner";
 public static final List<String> requests=new ArrayList<>();
 public static void coachSubmit(String name){coachSubmitted=true; coachApproved=false; coachName=name; if(!requests.contains("COACH"))requests.add("COACH");}
 public static void partnerSubmit(String name){partnerSubmitted=true; partnerApproved=false; partnerName=name; if(!requests.contains("PARTNER"))requests.add("PARTNER");}
 public static void approve(String role){ if(role.equals("COACH")){coachApproved=true;requests.remove("COACH");} if(role.equals("PARTNER")){partnerApproved=true;requests.remove("PARTNER");} }
 private DemoState(){}
}
