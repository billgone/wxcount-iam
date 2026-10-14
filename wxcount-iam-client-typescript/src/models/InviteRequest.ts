/* tslint:disable */
/* eslint-disable */

import { mapValues } from '../runtime';

export interface InviteRequest {

    email: string;

    teamId: string;
}

export function instanceOfInviteRequest(value: object): value is InviteRequest {
    const v = value as Record<string, unknown>;
    if (!('email' in value) || v['email'] === undefined) return false;
    if (!('teamId' in value) || v['teamId'] === undefined) return false;
    return true;
}

export function InviteRequestFromJSON(json: any): InviteRequest {
    return InviteRequestFromJSONTyped(json, false);
}

export function InviteRequestFromJSONTyped(json: any, ignoreDiscriminator: boolean): InviteRequest {
    if (json == null) {
        return json;
    }
    return {

        'email': json['email'],
        'teamId': json['teamId'],
    };
}

export function InviteRequestToJSON(json: any): InviteRequest {
    return InviteRequestToJSONTyped(json, false);
}

export function InviteRequestToJSONTyped(value?: InviteRequest | null, ignoreDiscriminator: boolean = false): any {
    if (value == null) {
        return value;
    }

    return {

        'email': value['email'],
        'teamId': value['teamId'],
    };
}
