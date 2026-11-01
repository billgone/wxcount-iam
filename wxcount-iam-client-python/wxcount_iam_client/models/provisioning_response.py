  # noqa: E501

from __future__ import annotations
import pprint
import re  # noqa: F401
import json

from datetime import datetime
from pydantic import BaseModel, ConfigDict, Field, StrictInt, StrictStr, field_validator
from typing import Any, ClassVar, Dict, List, Optional
from wxcount_iam_client.models.json_node import JsonNode
from typing import Optional, Set
from typing_extensions import Self
from pydantic_core import to_jsonable_python

class ProvisioningResponse(BaseModel):
     # noqa: E501
    current_step: Optional[StrictInt] = Field(default=None, alias="currentStep")
    error_message: Optional[StrictStr] = Field(default=None, alias="errorMessage")
    id: Optional[StrictInt] = None
    payload: Optional[JsonNode] = None
    processed_at: Optional[datetime] = Field(default=None, alias="processedAt")
    processed_by_admin_id: Optional[StrictInt] = Field(default=None, alias="processedByAdminId")
    request_type: Optional[StrictStr] = Field(default=None, alias="requestType")
    requested_by_admin_id: Optional[StrictInt] = Field(default=None, alias="requestedByAdminId")
    status: Optional[StrictStr] = None
    tenant_code: Optional[StrictStr] = Field(default=None, alias="tenantCode")
    tenant_name: Optional[StrictStr] = Field(default=None, alias="tenantName")
    total_steps: Optional[StrictInt] = Field(default=None, alias="totalSteps")
    __properties: ClassVar[List[str]] = ["currentStep", "errorMessage", "id", "payload", "processedAt", "processedByAdminId", "requestType", "requestedByAdminId", "status", "tenantCode", "tenantName", "totalSteps"]

    @field_validator('request_type')
    def request_type_validate_enum(cls, value):

        if value is None:
            return value

        if value not in set(['create_tenant', 'delete_tenant', 'resize_storage', 'change_plan', 'purge_data', 'toggle_status']):
            raise ValueError("must be one of enum values ('create_tenant', 'delete_tenant', 'resize_storage', 'change_plan', 'purge_data', 'toggle_status')")
        return value

    @field_validator('status')
    def status_validate_enum(cls, value):

        if value is None:
            return value

        if value not in set(['pending', 'approved', 'rejected', 'in_progress', 'triggered', 'completed', 'failed']):
            raise ValueError("must be one of enum values ('pending', 'approved', 'rejected', 'in_progress', 'triggered', 'completed', 'failed')")
        return value

    model_config = ConfigDict(
        validate_by_name=True,
        validate_by_alias=True,
        validate_assignment=True,
        protected_namespaces=(),
    )

    def to_str(self) -> str:

        return pprint.pformat(self.model_dump(by_alias=True))

    def to_json(self) -> str:

        return json.dumps(to_jsonable_python(self.to_dict()))

    @classmethod
    def from_json(cls, json_str: str) -> Optional[Self]:

        return cls.from_dict(json.loads(json_str))

    def to_dict(self) -> Dict[str, Any]:

        excluded_fields: Set[str] = set([
        ])

        _dict = self.model_dump(
            by_alias=True,
            exclude=excluded_fields,
            exclude_none=True,
        )

        if self.payload:
            _dict['payload'] = self.payload.to_dict()
        return _dict

    @classmethod
    def from_dict(cls, obj: Optional[Dict[str, Any]]) -> Optional[Self]:

        if obj is None:
            return None

        if not isinstance(obj, dict):
            return cls.model_validate(obj)

        _obj = cls.model_validate({
            "currentStep": obj.get("currentStep"),
            "errorMessage": obj.get("errorMessage"),
            "id": obj.get("id"),
            "payload": JsonNode.from_dict(obj["payload"]) if obj.get("payload") is not None else None,
            "processedAt": obj.get("processedAt"),
            "processedByAdminId": obj.get("processedByAdminId"),
            "requestType": obj.get("requestType"),
            "requestedByAdminId": obj.get("requestedByAdminId"),
            "status": obj.get("status"),
            "tenantCode": obj.get("tenantCode"),
            "tenantName": obj.get("tenantName"),
            "totalSteps": obj.get("totalSteps")
        })
        return _obj
