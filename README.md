# **Vacation Organizer Mobile Application**
*Course: D308 - Mobile Application Development*
*Creator: Justin Revuelta*
___
### Purpose of the Application
> This application was designed to allow users to store information regarding vacations they have planned. The app will allow users to input all vacation details including the ability to add excursion details.
___
### Rubric Showcase
**Rubric Step A**
> GitLab Project and Repository Creation:
![Repository_Creation_with_Branch_History](Repository_Creation_with_Branch_History.PNG)

> GitLab Link: https://gitlab.com/wgu-gitlab-environment/student-repos/jrevue1/d308-mobile-application-development-android.git

> Android Minimum APK Version: #26
> Android Target APK Version: #34

**Rubric: Starting the application & Add/Edit Vacations**
> Install the application on an Android smart device that supports APK version 26 or higher. (If possible, APK version 34, or higher, is preferred.)
> Launch the "Vacation Organizer" application. This will bring you to a welcome screen with two buttons: "View Current Vacation List" or "Create a New Vacation".
> If the "Create a New Vacation" button is pressed, you will be guided to an empty editable Vacation Details screen.
> If the "View Current Vacation List" button is pressed, you will guided to your Vacation List Screen. If you currently have Vacations saved in the app, they will be shown here.
> Clicking these vacations allows you to edit them if you so choose. If a vacation is present, click on one to be guided to a Vacation Info screen with a simple view of all your Vacation details.
> From here, you can click on the "Edit This Vacation" button which will guide you to the Vacation Details screen with the details of that Vacation listed in editable fields.
> If no vacations have been added in the application yet, you will have a blank screen in front of you waiting for vacations to be added.
> On the bottom right corner of the Vacation List screen there is a "+" symbol button. Clicking this button will also allow you to create a new vacation.

**Rubric: Vacation Details - Specific fields needed & Save/Edit/Delete Vacations**
> While in the Vacation Details screen, the details for a vacation are ready to edit. The details on the list will include a vacation title, destination, hotel/accommodation, excursions, and the start and end date for each vacation.
> Below these editable fields will be some buttons that you can press. You can save the vacation utilizing the "Save Vacation" button.
> You can choose to send the Vacation Details to someone via E-mail or SMS utilizing the "E-mail" or "SMS" buttons, or they can copy the information to their device's clipboard with the "Copy" button.
> You can also choose to delete the vacation entirely by pressing the "Delete Vacation" button. (Vacations can only be deleted if there are no excursions associated with them. If you try to delete a vaacation with an excursion, the app will throw an error message to the screen.)
> After you press the "Save Vacation" button, you will be guided to a Vacation Info screen. This screen will provide some more options for you.
> There will be two checkboxes that you can select to have your phone notify you on the start date of your vacation and/or on the end date of your vacation. Check them to turn the notifications on, or leave them unchecked to not receive the notifications.

**Rubric: Vacation Start/End Date Validation **
> Some pieces of information you should know when filling out your vacation details:
> If you attempt to set the end date before the start date, the user will be notified via a toast notification that the end date must be after the start date.
> If you do not input your date in the indicated format (MM-DD-YYYY), a toast message will populate informing the user that their input date must be in the correct format.
> You will not be able to save your vacation into the database until these fields are correctly filled out.

**Rubric: Excursions, Editing, & Excursions For Each Vacation**
> For excursions, you have the option to input a Excursion Title and Excursion Date either inside the Vacation Details screen or navigating through the Vacation Info screen to the Excursion Info screen.
> **Note: While you are one the Vacation Info Screen, you can press the "View Excursions" button to be guided to the Excursion Info screen.
> If entering a excursion through the Vacation Details screen, please input the Excursion Title and Excursion Date into the editable fields. Once completed, press the green "+" button for the excursion to be associated with the current vacation.
> If you have navigated to the Excursion Info screen, you will have a couple of options to choose from:
> 1. You can click on the "Add Excursion" button at the bottom of the screen. This will take you to a blank Excursion Details screen. You will have the ability to input the Title and Date of the Excursion, as well as check a box to be notified on the date of the excursion.
> 2. You can click on any existing excursion directly. If you do so, you will be taken to an Excursion Details screen with the information for that excursion populated for you. You can click the "Edit" button to edit those details and the "Save" button to save your changes.
     > If you have navigated to the Excursion Details screen from option 2 above, there will also be a "Delete" button which you can press to remove the excursion from the vacation and the database.
     > Any excursions that have been added to a particular vacation will be shown with those vacations on both the Vacation Info and Vacation Details screens.

**Rubric: Screen Layouts**
> All five requested screens are present in the application, as described, and includes appropriate GUI elements for each layout.

**Storyboard: Vacation Organizer App**
![Vacation_Organizer_StoryBoard](Vacation_Organizer_StoryBoard.png)

**Rubric: Signed APK Screenshot**
![Signed_APK_Confirmation](Signed_APK_Confirmation.png)