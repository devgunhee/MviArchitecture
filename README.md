# Implement mvi architecture in Android (Compose)
<br><br>

## what is mvi?

mvi is modern android architecture based on state managing system.
<br><br>

**Model (State)** : The data need to render UI

**View (UI)** : UI Component that drawn on the screen

**Intent(Event)** : Intention to change the State

<br><br>

<img src="/previews/mvi.webp" align="center" width="1000"/>
<br><br>

## what is sideEffect?

it is a hidden component between **Intent** and **Model**, which handles side effects.
A result of **Intent** is passed as an input value of **Model**.
At the same time, **Intent** asks another component to trigger a side effect.
A result of this side effect can be either nothing or a new **Intent**, which might run another side effect or could turn into an input value for **Model**.

<br><br><br>

## mvi follows UDF(Unidirectional data flow) pattern

A unidirectional data flow (UDF) is a design pattern where state flows down and events flow up

<br><br>

<img src="/previews/udf.png" align="center" width="1000"/>

<br><br>

## how to use?
<br>
<img src="/previews/howtouse.png" align="center" width="1000"/>
<br><br>

## reference

https://proandroiddev.com/mvi-a-new-member-of-the-mv-band-6f7f0d23bc8a

https://orbit-mvi.org/

https://github.com/airbnb/mavericks
