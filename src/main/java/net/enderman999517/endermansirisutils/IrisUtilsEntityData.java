package net.enderman999517.endermansirisutils;

public interface IrisUtilsEntityData {
    String getCurrentAppliedShader();
    void setCurrentAppliedShader(String previousShader);
    String getPreviousShader();
    void setPreviousShader(String previousShader);
    boolean getShouldUpdateShader();
    void setShouldUpdateShader(boolean shouldUpdateShader);
}
